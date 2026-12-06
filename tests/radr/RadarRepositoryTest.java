/*
 * XHSI XP12 Community Edition
 * XP12 modernization project: Boricua66
 * Added during XHSI XP12 development.
 * Last recorded development change: 2026-11-30.
 * Existing copyright and license notices are preserved.
 * SPDX-License-Identifier: GPL-2.0-or-later
 */

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import net.sourceforge.xhsi.model.WeatherRepository;
import net.sourceforge.xhsi.model.xplane.RadarPacketDecoder;
import net.sourceforge.xhsi.model.xplane.RadarPacketDecoder.WeatherPoint;

public class RadarRepositoryTest {

    private static int passed = 0;

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
        passed++;
        System.out.println("PASS: " + message);
    }

    private static boolean equal(float a, float b) {
        return Math.abs(a - b) < 0.00001f;
    }

    public static void main(String[] args) throws Exception {

        WeatherRepository repository =
                new WeatherRepository();

        check(!repository.updated(),
                "Initial reception status inactive");

        check(equal(repository.get_storm_level(0, 0), -2),
                "Initial unknown weather");

        byte[] legacy = new byte[61];
        legacy[0] = 5;

        repository.updateArea(10, 10, 0, legacy);

        check(equal(repository.get_storm_level(10, 10), 5),
                "Legacy weather processing preserved");

        repository.init();

        int records = 0;
        int wet = 0;
        int dry = 0;
        boolean directMatch = true;
        boolean interpolatedMatch = true;

        for (String line :
                Files.readAllLines(Paths.get(args[0]))) {

            if (!line.startsWith("HEX: ")) continue;

            String[] hex = line.substring(5).split("-");
            byte[] bytes = new byte[hex.length];

            for (int i = 0; i < hex.length; i++) {
                bytes[i] = (byte) Integer.parseInt(hex[i], 16);
            }

            List<WeatherPoint> points =
                    RadarPacketDecoder.decode(bytes, bytes.length);

            repository.updateRadarPoints(points);

            for (WeatherPoint p : points) {

                float expected = p.precipitation == 0
                        ? 0 : Math.max(1, p.precipitation * 9);

                float actual = repository.get_storm_level(
                        p.latitude, p.longitude);

                float interpolated =
                        repository.get_interpolated_storm_level(
                                p.latitude, p.longitude);

                directMatch &= equal(expected, actual);
                interpolatedMatch &= equal(expected, interpolated);

                records++;

                if (actual > 0) wet++;
                if (actual == 0) dry++;
            }
        }

        check(records == 20, "Twenty records processed");
        check(directMatch, "Direct intensity conversion correct");
        check(interpolatedMatch, "Fine resolution query compatible");
        check(wet == 10, "Ten precipitation samples");
        check(dry == 10, "Ten zero-precipitation samples");

        check(repository.updated(),
                "Modern reception status active");

        check(equal(repository.get_storm_level(0, 0), -2),
                "Unsampled weather remains unknown");

        check(equal(repository.get_storm_level(91, 0), -2),
                "Invalid latitude handled safely");

        check(equal(repository.get_storm_level(0, Float.NaN), -2),
                "Invalid longitude handled safely");

        repository.init();

        check(!repository.updated(),
                "Reception status reset");

        check(equal(repository.get_storm_level(
                42.03312f, -114.175f), -2),
                "Modern weather cache reset");

        System.out.println("ALL " + passed + " TESTS PASSED");
    }
}
