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
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

import net.sourceforge.xhsi.model.xplane.RadarPacketDecoder;
import net.sourceforge.xhsi.model.xplane.RadarPacketDecoder.WeatherPoint;
import net.sourceforge.xhsi.model.xplane.RadarWeatherGrid;

public class RadarCoverageTest {

    private static int passed;

    private static void check(boolean ok, String message) {

        if (!ok) throw new AssertionError(message);

        passed++;
        System.out.println("PASS: " + message);
    }

    private static boolean equal(float a, float b) {

        return Math.abs(a - b) < 0.000001f;
    }

    public static void main(String[] args) throws Exception {

        RadarWeatherGrid grid =
                new RadarWeatherGrid(100000, 60000L);

        List<WeatherPoint> all =
                new ArrayList<WeatherPoint>();

        TreeSet<Float> latitudes = new TreeSet<Float>();

        long now = 100000L;

        for (String line :
                Files.readAllLines(Paths.get(args[0]))) {

            if (!line.startsWith("HEX: ")) continue;

            String[] hex = line.substring(5).split("-");
            byte[] bytes = new byte[hex.length];

            for (int i = 0; i < hex.length; i++) {

                bytes[i] = (byte) Integer.parseInt(hex[i],16);
            }

            List<WeatherPoint> points =
                    RadarPacketDecoder.decode(bytes,bytes.length);

            grid.update(points,now);
            all.addAll(points);
        }

        check(all.size() == 20920,
                "Complete direct capture loaded");

        check(grid.size() == 20920,
                "All geographic samples retained");

        boolean exact = true;

        for (WeatherPoint p : all) {

            latitudes.add(p.latitude);

            exact &= equal(p.precipitation,
                    grid.precipitationAt(
                            p.latitude,p.longitude,now));
        }

        check(exact,"All original precipitation values preserved");

        int pairs = 0;
        int unknown = 0;
        int incorrect = 0;
        int wetDry = 0;

        for (int i = 1; i < all.size(); i++) {

            WeatherPoint a = all.get(i - 1);
            WeatherPoint b = all.get(i);

            if (Math.abs(a.latitude - b.latitude) > 0.0001 ||
                Math.abs(b.longitude - a.longitude - 0.02201)
                        > 0.0001) {

                continue;
            }

            pairs++;

            if ((a.precipitation == 0) !=
                    (b.precipitation == 0)) {

                wetDry++;
            }

            float left = a.longitude +
                    (b.longitude - a.longitude) * 0.49f;

            float right = a.longitude +
                    (b.longitude - a.longitude) * 0.51f;

            float first = grid.precipitationAt(
                    a.latitude,left,now);

            float second = grid.precipitationAt(
                    b.latitude,right,now);

            if (first == RadarWeatherGrid.UNKNOWN ||
                    second == RadarWeatherGrid.UNKNOWN) {

                unknown++;
            }

            if (!equal(first,a.precipitation) ||
                    !equal(second,b.precipitation)) {

                incorrect++;
            }
        }

        System.out.println("Adjacent pairs tested: " + pairs);
        System.out.println("Wet/dry boundaries tested: " + wetDry);
        System.out.println("Artificial gaps: " + unknown);
        System.out.println("Incorrect nearest values: " + incorrect);

        check(pairs > 20000,
                "Representative adjacent sample coverage");

        check(unknown == 0,
                "No artificial gaps between sampled neighbors");

        check(incorrect == 0 && wetDry > 0,
                "Nearest samples and wet/dry boundaries preserved");

        float previous = Float.NaN;
        float gapMiddle = 0;
        float largestGap = 0;

        for (float latitude : latitudes) {

            if (!Float.isNaN(previous) &&
                    latitude - previous > largestGap) {

                largestGap = latitude - previous;
                gapMiddle = (latitude + previous) / 2;
            }

            previous = latitude;
        }

        check(largestGap > 1.0 &&
                grid.precipitationAt(
                        gapMiddle,all.get(0).longitude,now)
                        == RadarWeatherGrid.UNKNOWN,
                "Large unsampled geographic gap remains unknown");

        WeatherPoint first = all.get(0);

        check(grid.precipitationAt(
                first.latitude,first.longitude,now + 60000)
                == RadarWeatherGrid.UNKNOWN,
                "Expired weather remains unknown");

        check(grid.precipitationAt(0,0,now)
                == RadarWeatherGrid.UNKNOWN,
                "Unrelated geographic locations remain unknown");

        System.out.println("ALL " + passed + " TESTS PASSED");
    }
}
