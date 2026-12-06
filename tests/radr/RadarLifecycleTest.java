/*
 * XHSI XP12 Community Edition
 * XP12 modernization project: Boricua66
 * Added during XHSI XP12 development.
 * Last recorded development change: 2026-11-30.
 * Existing copyright and license notices are preserved.
 * SPDX-License-Identifier: GPL-2.0-or-later
 */

import java.net.*;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.lang.reflect.Field;

import net.sourceforge.xhsi.model.xplane.XPlaneWeatherReceiver;

public class RadarLifecycleTest {

    private static int passed;

    private static final byte[] REQUEST = {
        'R','A','D','R',0,'5','0',0
    };

    private static final byte[] STOP = {
        'R','A','D','R',0,'0',0
    };

    private static void check(boolean ok, String message) {

        if (!ok) throw new AssertionError(message);

        passed++;
        System.out.println("PASS: " + message);
    }

    private static DatagramPacket receive(
            DatagramSocket socket, int timeout)
            throws Exception {

        socket.setSoTimeout(timeout);

        byte[] buffer = new byte[1600];

        DatagramPacket packet =
                new DatagramPacket(buffer, buffer.length);

        socket.receive(packet);

        return packet;
    }

    private static boolean matches(
            DatagramPacket packet, byte[] expected) {

        return packet.getAddress().isLoopbackAddress() &&
                packet.getPort() == 48003 &&
                Arrays.equals(
                    Arrays.copyOfRange(
                        packet.getData(),
                        packet.getOffset(),
                        packet.getOffset() + packet.getLength()),
                    expected);
    }

    private static boolean quiet(
            DatagramSocket socket, int timeout)
            throws Exception {

        try {
            receive(socket, timeout);
            return false;
        } catch (SocketTimeoutException expected) {
            return true;
        }
    }

    private static long lastPacket(
            XPlaneWeatherReceiver receiver)
            throws Exception {

        Field field = XPlaneWeatherReceiver.class
                .getDeclaredField("lastDirectPacket");

        field.setAccessible(true);

        synchronized (receiver) {
            return field.getLong(receiver);
        }
    }

    private static boolean awaitPacket(
            XPlaneWeatherReceiver receiver,
            long previous) throws Exception {

        long deadline = System.nanoTime() + 3000000000L;

        while (System.nanoTime() < deadline) {

            if (lastPacket(receiver) != previous) {
                return true;
            }

            Thread.sleep(20);
        }

        return false;
    }

    private static void transmit(
            DatagramSocket socket) throws Exception {

        ByteBuffer buffer = ByteBuffer.allocate(1205)
                .order(ByteOrder.LITTLE_ENDIAN);

        buffer.put(new byte[] {'R','A','D','R','5'});

        for (int i = 0; i < 50; i++) {

            buffer.putFloat(-112.0f + i * 0.02201f);
            buffer.putFloat(40.79f);
            buffer.putFloat(2250.0f);
            buffer.putFloat(2750.0f);
            buffer.putFloat(0.5f);
            buffer.putFloat(0.4f);
        }

        socket.send(new DatagramPacket(
                buffer.array(), buffer.capacity(),
                InetAddress.getByName("127.0.0.1"),
                48003));
    }

    public static void main(String[] args) throws Exception {

        InetAddress local =
                InetAddress.getByName("127.0.0.1");

        System.setProperty("xhsi.weather.direct", "true");

        try (
            DatagramSocket requests = new DatagramSocket(
                    new InetSocketAddress(local,49000));

            DatagramSocket responses = new DatagramSocket(
                    new InetSocketAddress(local,49001))
        ) {

            XPlaneWeatherReceiver receiver =
                    new XPlaneWeatherReceiver(48003,false,"");

            try {

                receiver.start();

                check(matches(receive(requests,5000),REQUEST),
                        "Initial 50-point acquisition request");

                // Simulate X-Plane not responding at startup.
                long start = System.nanoTime();

                check(matches(receive(requests,20000),REQUEST),
                        "Automatic startup retry");

                double elapsed =
                        (System.nanoTime() - start) / 1.0e9;

                check(elapsed >= 14.0 && elapsed <= 20.0,
                        "Startup retry interval respected");

                transmit(responses);

                check(awaitPacket(receiver,0),
                        "Delayed simulator response accepted");

                long previous = lastPacket(receiver);

                // Simulate interruption of the established feed.
                check(matches(receive(requests,20000),REQUEST),
                        "Automatic feed recovery request");

                transmit(responses);

                check(awaitPacket(receiver,previous),
                        "Weather reception recovered");

                check(quiet(requests,2000),
                        "No immediate repeated acquisition request");

                receiver.signal_stop();

                check(matches(receive(requests,3000),STOP),
                        "Correct zero-point termination request");

                receiver.join(3000);

                check(!receiver.isAlive(),
                        "Weather receiver thread terminated");

            } finally {

                receiver.signal_stop();
                receiver.join(3000);
            }

            System.setProperty("xhsi.weather.direct", "false");

            XPlaneWeatherReceiver passive =
                    new XPlaneWeatherReceiver(48003,false,"");

            try {

                passive.start();

                check(quiet(requests,2000),
                        "Passive mode sends no acquisition request");

                passive.signal_stop();
                passive.join(3000);

                check(!passive.isAlive(),
                        "Passive receiver terminates");

                check(quiet(requests,1000),
                        "Passive mode sends no termination request");

            } finally {

                passive.signal_stop();
                passive.join(3000);
            }
        }

        System.out.println("ALL " + passed + " TESTS PASSED");
    }
}
