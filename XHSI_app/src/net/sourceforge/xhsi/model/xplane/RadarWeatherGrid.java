/*
 * XHSI XP12 Community Edition
 * XP12 modernization project: Boricua66
 * Added during XHSI XP12 development.
 * Last recorded development change: 2026-11-30.
 * Existing copyright and license notices are preserved.
 * SPDX-License-Identifier: GPL-2.0-or-later
 */

package net.sourceforge.xhsi.model.xplane;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.sourceforge.xhsi.model.xplane.RadarPacketDecoder.WeatherPoint;

/**
 * Bounded geographic weather sample cache.
 * Uses measured longitude spacing and bounded nearest-sample lookup.
 */
public final class RadarWeatherGrid {

    public static final float UNKNOWN = -2.0f;

    private static final int CELLS_PER_DEGREE = 120;
    private static final int LAT_CELLS = 180 * CELLS_PER_DEGREE;
    private static final int LON_CELLS = 360 * CELLS_PER_DEGREE;

    private static final double LAT_STEP = 1.0 / 60.0;

    private double longitudeStep = LAT_STEP;

    private final int maxCells;
    private final long maxAgeMillis;

    private final LinkedHashMap<Long, Sample> cells =
            new LinkedHashMap<Long, Sample>();

    private static final class Sample {

        final float latitude;
        final float longitude;
        final float precipitation;
        final long timestamp;

        Sample(WeatherPoint point, long timestamp) {

            this.latitude = point.latitude;
            this.longitude = point.longitude;
            this.precipitation = point.precipitation;
            this.timestamp = timestamp;
        }
    }

    public RadarWeatherGrid(int maxCells, long maxAgeMillis) {

        if (maxCells <= 0 || maxAgeMillis <= 0) {
            throw new IllegalArgumentException(
                    "Invalid weather grid limits");
        }

        this.maxCells = maxCells;
        this.maxAgeMillis = maxAgeMillis;
    }

    private static double normalize(double lon) {

        return ((lon + 180.0) % 360.0 + 360.0)
                % 360.0 - 180.0;
    }

    private static double lonDistance(double a, double b) {

        return Math.abs(normalize(a - b));
    }

    private static int latitudeCell(double lat) {

        return Math.min(LAT_CELLS - 1,
                (int) Math.floor(
                        (lat + 90.0) * CELLS_PER_DEGREE));
    }

    private static int longitudeCell(double lon) {

        return Math.min(LON_CELLS - 1,
                (int) Math.floor(
                        (normalize(lon) + 180.0)
                        * CELLS_PER_DEGREE));
    }

    private static long key(int y, int x) {

        return (long) y * LON_CELLS + x;
    }

    private void learnSpacing(List<WeatherPoint> points) {

        double minimum = Double.MAX_VALUE;
        double maximum = 0.0;
        int count = 0;

        for (int i = 1; i < points.size(); i++) {

            WeatherPoint a = points.get(i - 1);
            WeatherPoint b = points.get(i);

            if (Math.abs(a.latitude - b.latitude) > 0.0001) {
                continue;
            }

            double spacing = lonDistance(
                    a.longitude, b.longitude);

            if (spacing >= 0.01 && spacing <= 0.5) {

                minimum = Math.min(minimum, spacing);
                maximum = Math.max(maximum, spacing);
                count++;
            }
        }

        if (count >= 3 && maximum <= minimum * 1.02) {

            longitudeStep = (minimum + maximum) / 2.0;
        }
    }

    public synchronized void update(
            List<WeatherPoint> points, long now) {

        learnSpacing(points);

        for (WeatherPoint point : points) {

            long key = key(
                    latitudeCell(point.latitude),
                    longitudeCell(point.longitude));

            cells.remove(key);
            cells.put(key, new Sample(point, now));

            while (cells.size() > maxCells) {

                Iterator<Long> oldest =
                        cells.keySet().iterator();

                oldest.next();
                oldest.remove();
            }
        }
    }

    public synchronized float precipitationAt(
            float lat, float lon, long now) {

        if (Float.isNaN(lat) || Float.isInfinite(lat) ||
                Float.isNaN(lon) || Float.isInfinite(lon) ||
                lat < -90.0f || lat > 90.0f ||
                lon < -180.0f || lon > 180.0f) {

            throw new IllegalArgumentException(
                    "Invalid geographic coordinates");
        }

        double latHalf = LAT_STEP * 0.51;
        double lonHalf = longitudeStep * 0.51;

        int y = latitudeCell(lat);
        int x = longitudeCell(lon);

        int yRadius = (int) Math.ceil(
                latHalf * CELLS_PER_DEGREE);

        int xRadius = (int) Math.ceil(
                lonHalf * CELLS_PER_DEGREE);

        Sample best = null;
        double bestDistance = Double.MAX_VALUE;

        for (int dy = -yRadius; dy <= yRadius; dy++) {

            int yy = y + dy;

            if (yy < 0 || yy >= LAT_CELLS) continue;

            for (int dx = -xRadius; dx <= xRadius; dx++) {

                int xx = Math.floorMod(x + dx, LON_CELLS);

                Sample sample = cells.get(key(yy, xx));

                if (sample == null ||
                        now < sample.timestamp ||
                        now - sample.timestamp >= maxAgeMillis) {
                    continue;
                }

                double dLat = Math.abs(
                        (double) lat - sample.latitude);

                double dLon = lonDistance(
                        lon, sample.longitude);

                if (dLat > latHalf || dLon > lonHalf) {
                    continue;
                }

                double a = dLat / LAT_STEP;
                double b = dLon / longitudeStep;
                double distance = a * a + b * b;

                if (distance < bestDistance) {

                    best = sample;
                    bestDistance = distance;
                }

                if (distance == 0.0) {

                    return sample.precipitation;
                }
            }
        }

        return best == null ? UNKNOWN : best.precipitation;
    }

    public synchronized void expire(long now) {

        Iterator<Map.Entry<Long, Sample>> iterator =
                cells.entrySet().iterator();

        while (iterator.hasNext()) {

            Sample sample = iterator.next().getValue();

            if (now < sample.timestamp ||
                    now - sample.timestamp >= maxAgeMillis) {

                iterator.remove();
            }
        }
    }

    public synchronized int size() {
        return cells.size();
    }

    public synchronized void clear() {

        cells.clear();
        longitudeStep = LAT_STEP;
    }
}
