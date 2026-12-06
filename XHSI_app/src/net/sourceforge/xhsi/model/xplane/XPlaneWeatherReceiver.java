/*
 * XHSI XP12 Community Edition
 * XP12 modernization project: Boricua66
 * Modified from upstream XHSI revision 457.
 * Last recorded development change: 2026-11-30.
 * Existing copyright and license notices are preserved.
 */

/**
* XPlaneWeatherReceiver.java
* 
* Establishes a datagram socket and receives flight simulator data packages
* send X-Plane (pad controller). The received data is forwarded to 
* XPlaneWeatherPacketDecoder. 
* 
* Copyright (C) 2017  Nicolas Carel
* 
* This program is free software; you can redistribute it and/or
* modify it under the terms of the GNU General Public License
* as published by the Free Software Foundation; either version 2 
* of the License, or (at your option) any later version.
*
* This library is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
* GNU General Public License for more details.
* 
* You should have received a copy of the GNU Lesser General Public
* License along with this library; if not, write to the Free Software
* Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301  USA
*/
package net.sourceforge.xhsi.model.xplane;

import java.net.*;
import java.util.ArrayList;
import java.util.logging.Logger;
import java.io.*;


import net.sourceforge.xhsi.StoppableThread;
import net.sourceforge.xhsi.XHSIStatus;


public class XPlaneWeatherReceiver extends StoppableThread {

    MulticastSocket datagram_socket;
    byte[] receive_buffer;
    ArrayList<XPlaneDataPacketObserver> reception_observers;
    boolean has_reception;
    boolean sender_known;
    boolean multicast_recv;

    private static Logger logger = Logger.getLogger("net.sourceforge.xhsi");

    
    public XPlaneWeatherReceiver(int listen_port, boolean multicast, String group_str) throws Exception {
        super();
        // Standard Ethernet MTU is 1524
        this.receive_buffer = new byte[1600];

        this.datagram_socket = new MulticastSocket(listen_port);
        this.datagram_socket.setSoTimeout(1000);
        this.reception_observers = new ArrayList<XPlaneDataPacketObserver>();
        this.keep_running = true;
        this.has_reception = true;
        this.sender_known = false;
        this.multicast_recv = multicast;
        if ( multicast ) {
            logger.config("Joining multicast group " + group_str);
            InetAddress group = InetAddress.getByName(group_str);        	
            this.datagram_socket.joinGroup(group);
        } 
    }

    public DatagramPacket receiveXPlanePacket() throws IOException {
        DatagramPacket packet = new DatagramPacket(receive_buffer, receive_buffer.length);
        datagram_socket.receive(packet);
        logger.finest("Receiving weather from port " + packet.getAddress().getHostAddress() + ":" + packet.getPort());
        /*
         * Dont't notify XPlaneUDPSender, weather data can be send by a separate X-Plane instance
         * 
         
        if ( ! sender_known ) {
            // intercept the sender's (X-Plane's) address and port
            InetAddress orig_address = packet.getAddress();
            int orig_port = packet.getPort();
            XPlaneUDPSender.get_instance().setDestination(datagram_socket, orig_address, orig_port);
            sender_known = true;
        }
        */
        return packet;
    }
    
    /**
     * Optional direct XP12 weather acquisition.
     * Requests data on the existing receiving socket.
     */
    private final boolean directEnabled =
            Boolean.getBoolean("xhsi.weather.direct");

    private int startupAttempts = 0;
    private boolean directSeen = false;
    private boolean recoveryUsed = false;

    private long lastDirectRequest;
    private long lastDirectPacket;

    private synchronized void requestDirectRadar() {

        if (!keep_running || !directEnabled || multicast_recv) {
            return;
        }

        long now = System.nanoTime();

        if (startupAttempts > 0 &&
                now - lastDirectRequest < 15000000000L) {
            return;
        }

        if (directSeen) {

            if (recoveryUsed ||
                    now - lastDirectPacket < 15000000000L) {
                return;
            }

            recoveryUsed = true;

        } else if (startupAttempts >= 4) {
            return;
        }

        startupAttempts++;
        lastDirectRequest = now;

        byte[] request = new byte[] {
            'R', 'A', 'D', 'R', 0, '5', '0', 0
        };

        try {
            datagram_socket.send(new DatagramPacket(
                    request, request.length,
                    InetAddress.getByName("127.0.0.1"), 49000));

            logger.info("XP12 direct RADR requested: "
                    + "50 points/frame, attempt "
                    + startupAttempts);

        } catch (IOException e) {
            logger.warning("Direct RADR request failed: "
                    + e.getMessage());
        }
    }

    private synchronized void noteDirectPacket(
            DatagramPacket packet) {

        if (!directEnabled || multicast_recv ||
                startupAttempts == 0 ||
                !packet.getAddress().isLoopbackAddress() ||
                packet.getPort() != 49001) {
            return;
        }

        byte[] data = packet.getData();
        int length = packet.getLength();

        if (length < 29 || (length - 5) % 24 != 0 ||
                data[0] != 'R' || data[1] != 'A' ||
                data[2] != 'D' || data[3] != 'R') {
            return;
        }

        if (!directSeen) {
            logger.info("Direct RADR packet size: "
                    + length + " bytes, records: "
                    + ((length - 5) / 24));
        }

        directSeen = true;
        lastDirectPacket = System.nanoTime();
    }

    @Override
    public synchronized void signal_stop() {

        super.signal_stop();

        try {

            if (directEnabled && !multicast_recv &&
                    directSeen &&
                    !datagram_socket.isClosed() &&
                    System.nanoTime() - lastDirectPacket
                            < 6000000000L) {

                byte[] stop = new byte[] {
                    'R', 'A', 'D', 'R', 0, '0', 0
                };

                datagram_socket.send(new DatagramPacket(
                        stop, stop.length,
                        InetAddress.getByName("127.0.0.1"),
                        49000));

                logger.info("XP12 direct RADR stop requested");
            }

        } catch (IOException e) {
            logger.warning("Direct RADR stop failed: "
                    + e.getMessage());

        } finally {
            datagram_socket.close();
            XHSIStatus.weather_receiving = false;
            logger.info("Weather receiver socket closed");
        }
    }

    public void run() {

        if (directEnabled && multicast_recv) {
            logger.warning(
                    "Direct RADR unavailable in multicast mode");
        }

        logger.fine("X-Plane receiver listening weather on port "
                + datagram_socket.getLocalPort());

        while (this.keep_running) {

            requestDirectRadar();

            try {

                DatagramPacket packet = receiveXPlanePacket();

                if (!keep_running) break;

                noteDirectPacket(packet);

                XHSIStatus.weather_receiving = true;

                if (!this.has_reception) {
                    this.has_reception = true;
                    logger.info("Weather UDP reception re-established");
                }

                for (int i = 0;
                        i < reception_observers.size(); i++) {

                    reception_observers.get(i).new_sim_data(
                            packet.getData(), packet.getLength());
                }

            } catch (SocketTimeoutException ste) {

                XHSIStatus.weather_receiving = false;

                if (this.has_reception) {
                    logger.warning("No weather UDP reception");
                    this.has_reception = false;
                }

            } catch (IOException ioe) {

                if (!keep_running) break;

                logger.warning(
                        "Caught I/O error while waiting for weather UDP packets! ("
                        + ioe.toString() + ")");

            } catch (Exception e) {

                logger.warning(
                        "Caught error while waiting for weather UDP packets! ("
                        + e.toString() + " / " + e.getMessage() + ")");
            }
        }

        datagram_socket.close();
        XHSIStatus.weather_receiving = false;
        logger.fine("X-Plane receiver stopped");
    }

    public void add_reception_observer(XPlaneDataPacketObserver observer) {
        this.reception_observers.add(observer);
    }


}
