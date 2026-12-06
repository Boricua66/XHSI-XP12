/*
 * XHSI XP12 Community Edition
 * XP12 modernization project: Boricua66
 * Added during XHSI XP12 development.
 * Last recorded development change: 2026-11-30.
 * Existing copyright and license notices are preserved.
 * SPDX-License-Identifier: GPL-2.0-or-later
 */

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import net.sourceforge.xhsi.model.xplane.RadarPacketDecoder;
import net.sourceforge.xhsi.model.xplane.RadarPacketDecoder.WeatherPoint;

public class RadarDecoderTest {

    private static void check(boolean valid, String message) {
        if (!valid) {
            throw new AssertionError(message);
        }
        System.out.println("PASS: " + message);
    }

    private static void reject(byte[] packet, int length,
                               String message) {
        try {
            RadarPacketDecoder.decode(packet, length);
        } catch (IllegalArgumentException expected) {
            System.out.println("PASS: " + message);
            return;
        }
        throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {

        int packets = 0;
        int records = 0;
        int wet = 0;
        int dry = 0;
        byte[] sample = null;

        for (String line : Files.readAllLines(Paths.get(args[0]))) {

            if (!line.startsWith("HEX: ")) {
                continue;
            }

            String[] hex = line.substring(5).split("-");
            byte[] bytes = new byte[hex.length];

            for (int i = 0; i < hex.length; i++) {
                bytes[i] = (byte) Integer.parseInt(hex[i], 16);
            }

            List<WeatherPoint> points =
                    RadarPacketDecoder.decode(bytes, bytes.length);

            packets++;
            records += points.size();

            if (sample == null) {
                sample = bytes.clone();

                WeatherPoint first = points.get(0);

                check(Math.abs(first.longitude + 114.175f)
                      < 0.001f, "First longitude");

                check(Math.abs(first.latitude - 42.03312f)
                      < 0.0001f, "First latitude");

                check(Math.abs(first.precipitation - 0.2408141f)
                      < 0.000001f, "First precipitation ratio");
            }

            for (WeatherPoint point : points) {
                if (point.precipitation > 0) {
                    wet++;
                } else {
                    dry++;
                }
            }
        }

        check(packets == 2, "Two captured packets");
        check(records == 20, "Twenty weather records");
        check(wet == 10, "Ten precipitation records");
        check(dry == 10, "Ten clear-weather records");

        reject(null, 0, "Null packet rejected");

        reject(sample, 4, "Short packet rejected");

        reject(sample, sample.length - 1,
               "Truncated packet rejected");

        reject(sample, sample.length + 1,
               "Oversized length rejected");

        byte[] badHeader = sample.clone();
        badHeader[0] = 'X';

        reject(badHeader, badHeader.length,
               "Incorrect header rejected");

        byte[] badLatitude = sample.clone();

        ByteBuffer.wrap(badLatitude)
                .order(ByteOrder.LITTLE_ENDIAN)
                .putFloat(9, 91.0f);

        reject(badLatitude, badLatitude.length,
               "Invalid latitude rejected");

        byte[] badPrecipitation = sample.clone();

        ByteBuffer.wrap(badPrecipitation)
                .order(ByteOrder.LITTLE_ENDIAN)
                .putFloat(25, 1.5f);

        reject(badPrecipitation, badPrecipitation.length,
               "Invalid precipitation rejected");

        byte[] badNaN = sample.clone();

        ByteBuffer.wrap(badNaN)
                .order(ByteOrder.LITTLE_ENDIAN)
                .putFloat(25, Float.NaN);

        reject(badNaN, badNaN.length,
               "NaN precipitation rejected");

        byte[] badInfinity = sample.clone();

        ByteBuffer.wrap(badInfinity)
                .order(ByteOrder.LITTLE_ENDIAN)
                .putFloat(5, Float.POSITIVE_INFINITY);

        reject(badInfinity, badInfinity.length,
               "Infinite coordinate rejected");

        System.out.println("ALL 16 TESTS PASSED");
    }
}
