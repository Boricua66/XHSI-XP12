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
import java.util.ArrayList;
import java.util.List;

import net.sourceforge.xhsi.model.xplane.RadarPacketDecoder;
import net.sourceforge.xhsi.model.xplane.RadarPacketDecoder.WeatherPoint;
import net.sourceforge.xhsi.model.xplane.RadarWeatherGrid;

public class RadarWeatherGridTest {

    private static int passed = 0;

    private static void check(boolean valid, String message) {
        if (!valid) {
            throw new AssertionError(message);
        }
        passed++;
        System.out.println("PASS: " + message);
    }

    private static boolean equal(float a, float b) {
        return Math.abs(a - b) < 0.000001f;
    }

    private static List<WeatherPoint> point(
            float lat, float lon, float precipitation) {

        ByteBuffer buffer = ByteBuffer.allocate(29)
                .order(ByteOrder.LITTLE_ENDIAN);

        buffer.put(new byte[] {'R','A','D','R','5'});
        buffer.putFloat(lon);
        buffer.putFloat(lat);
        buffer.putFloat(2250);
        buffer.putFloat(2750);
        buffer.putFloat(0.5f);
        buffer.putFloat(precipitation);

        return RadarPacketDecoder.decode(
                buffer.array(), buffer.capacity());
    }

    public static void main(String[] args) throws Exception {

        long now = 100000L;

        List<WeatherPoint> points =
                new ArrayList<WeatherPoint>();

        for (String line :
                Files.readAllLines(Paths.get(args[0]))) {

            if (!line.startsWith("HEX: ")) {
                continue;
            }

            String[] hex = line.substring(5).split("-");
            byte[] bytes = new byte[hex.length];

            for (int i = 0; i < hex.length; i++) {
                bytes[i] = (byte) Integer.parseInt(hex[i], 16);
            }

            points.addAll(
                    RadarPacketDecoder.decode(bytes, bytes.length));
        }

        RadarWeatherGrid grid =
                new RadarWeatherGrid(1000, 60000L);

        check(grid.size() == 0, "Empty initial grid");

        check(equal(grid.precipitationAt(0, 0, now),
                RadarWeatherGrid.UNKNOWN),
                "Unsampled location remains unknown");

        grid.update(points, now);

        check(grid.size() == 20,
                "Twenty distinct captured cells stored");

        int wet = 0;
        int dry = 0;
        boolean allMatch = true;

        for (WeatherPoint p : points) {

            float actual = grid.precipitationAt(
                    p.latitude, p.longitude, now);

            if (!equal(actual, p.precipitation)) {
                allMatch = false;
            }

            if (actual > 0) wet++;
            if (actual == 0) dry++;
        }

        check(allMatch, "All captured values preserved");
        check(wet == 10, "Ten precipitation cells");
        check(dry == 10, "Ten sampled zero-precipitation cells");

        WeatherPoint first = points.get(0);

        check(equal(grid.precipitationAt(
                first.latitude, first.longitude, now + 59999),
                first.precipitation),
                "Sample valid before expiration");

        check(equal(grid.precipitationAt(
                first.latitude, first.longitude, now + 60000),
                RadarWeatherGrid.UNKNOWN),
                "Sample unknown at expiration");

        grid.expire(now + 60000);

        check(grid.size() == 0, "Expired cells removed");

        grid.update(point(40, -110, 0.25f), now);
        grid.update(point(40, -110, 0.75f), now + 1);

        check(grid.size() == 1, "Repeated cell not duplicated");

        check(equal(grid.precipitationAt(
                40, -110, now + 1), 0.75f),
                "Latest sample replaces older value");

        grid.update(point(0, 180, 0.5f), now);

        check(equal(grid.precipitationAt(
                0, -180, now), 0.5f),
                "International date line normalization");

        grid.update(point(90, 0, 0.4f), now);

        check(equal(grid.precipitationAt(
                90, 0, now), 0.4f),
                "North latitude boundary");

        grid.update(point(-90, 0, 0.6f), now);

        check(equal(grid.precipitationAt(
                -90, 0, now), 0.6f),
                "South latitude boundary");

        RadarWeatherGrid bounded =
                new RadarWeatherGrid(2, 60000L);

        bounded.update(point(10, 10, 0.1f), now);
        bounded.update(point(20, 20, 0.2f), now + 1);
        bounded.update(point(30, 30, 0.3f), now + 2);

        check(bounded.size() == 2,
                "Cache capacity enforced");

        check(equal(bounded.precipitationAt(
                10, 10, now + 2),
                RadarWeatherGrid.UNKNOWN),
                "Oldest cell evicted");

        check(equal(bounded.precipitationAt(
                30, 30, now + 2), 0.3f),
                "Newest cell retained");

        bounded.clear();

        check(bounded.size() == 0,
                "Grid reset successful");

        System.out.println("ALL " + passed + " TESTS PASSED");
    }
}
