/*
 * XHSI XP12 Community Edition
 * XP12 modernization project: Boricua66
 * Added during XHSI XP12 development.
 * Last recorded development change: 2026-11-30.
 * Existing copyright and license notices are preserved.
 * SPDX-License-Identifier: GPL-2.0-or-later
 */

package net.sourceforge.xhsi.model.xplane;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;

/**
 * X-Plane 12 RADR weather packet decoder.
 * Preserves geographic coordinates and precipitation ratios.
 */
public final class RadarPacketDecoder {

    public static final int HEADER_SIZE = 5;
    public static final int RECORD_SIZE = 24;

    private RadarPacketDecoder() {
    }

    public static final class WeatherPoint {

        public final float longitude;
        public final float latitude;
        public final float cloudBase;
        public final float cloudTop;
        public final float cloudRatio;
        public final float precipitation;

        private WeatherPoint(
                float longitude,
                float latitude,
                float cloudBase,
                float cloudTop,
                float cloudRatio,
                float precipitation) {

            this.longitude = longitude;
            this.latitude = latitude;
            this.cloudBase = cloudBase;
            this.cloudTop = cloudTop;
            this.cloudRatio = cloudRatio;
            this.precipitation = precipitation;
        }
    }

    private static boolean finite(float value) {
        return !Float.isNaN(value) &&
               !Float.isInfinite(value);
    }

    public static List<WeatherPoint> decode(
            byte[] packet, int length) {

        if (packet == null ||
                length < HEADER_SIZE + RECORD_SIZE ||
                length > packet.length ||
                (length - HEADER_SIZE) % RECORD_SIZE != 0) {
            throw new IllegalArgumentException(
                    "Invalid RADR packet length");
        }

        if (packet[0] != 'R' ||
                packet[1] != 'A' ||
                packet[2] != 'D' ||
                packet[3] != 'R') {
            throw new IllegalArgumentException(
                    "Invalid RADR packet identifier");
        }

        ByteBuffer buffer = ByteBuffer.wrap(packet, 0, length)
                .order(ByteOrder.LITTLE_ENDIAN);

        buffer.position(HEADER_SIZE);

        List<WeatherPoint> points =
                new ArrayList<WeatherPoint>();

        while (buffer.remaining() >= RECORD_SIZE) {

            float lon = buffer.getFloat();
            float lat = buffer.getFloat();
            float base = buffer.getFloat();
            float top = buffer.getFloat();
            float cloud = buffer.getFloat();
            float precip = buffer.getFloat();

            if (!finite(lon) ||
                    !finite(lat) ||
                    !finite(base) ||
                    !finite(top) ||
                    !finite(cloud) ||
                    !finite(precip) ||
                    lon < -180.0f || lon > 180.0f ||
                    lat < -90.0f || lat > 90.0f ||
                    cloud < 0.0f || cloud > 1.0f ||
                    precip < 0.0f || precip > 1.0f) {

                throw new IllegalArgumentException(
                        "Invalid RADR weather record");
            }

            points.add(new WeatherPoint(
                    lon, lat, base, top, cloud, precip));
        }

        return points;
    }
}
