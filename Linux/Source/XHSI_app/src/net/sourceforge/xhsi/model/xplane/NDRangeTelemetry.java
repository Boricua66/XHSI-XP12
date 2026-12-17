/*
 * XHSI XP12 Community Edition - ND-RANGE-001, Java receiver stage J1.
 * SPDX-License-Identifier: GPL-2.0-or-later
 */
package net.sourceforge.xhsi.model.xplane;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** Immutable validated aircraft range telemetry. No display or control changes. */
public final class NDRangeTelemetry {
    public static final int FIRST_ID = 227, FIELD_COUNT = 13, PACKET_SIZE = 112;
    public static final long MAX_AGE_NANOS = 3000000000L;
    public final int pilotIndex, copilotIndex;
    public final int pilotNm, copilotNm;
    private final int[] steps;
    private final long receivedNanos;

    private NDRangeTelemetry(int pi, int pn, int ci, int cn, int[] steps, long received) {
        this.pilotIndex = pi; this.pilotNm = pn;
        this.copilotIndex = ci; this.copilotNm = cn;
        this.steps = steps.clone(); this.receivedNanos = received;
    }
    public int[] rangeSteps() { return steps.clone(); }
    public boolean isFresh(long now) {
        long elapsed = now - receivedNanos;
        return elapsed >= 0 && elapsed <= MAX_AGE_NANOS;
    }
    public static boolean isDedicatedPacket(byte[] data, int length) {
        if (data == null || length < 12 || length > data.length) return false;
        if (data[0] != 'A' || data[1] != 'V' || data[2] != 'I' || data[3] != 'O') return false;
        int first = ByteBuffer.wrap(data).order(ByteOrder.BIG_ENDIAN).getInt(8);
        return first >= FIRST_ID && first < FIRST_ID + FIELD_COUNT;
    }
    private static boolean whole(float v) {
        return Float.isFinite(v) && v == Math.rint(v) && v >= -1 && v < 2147483648.0;
    }
    private static boolean validSide(float idx, float nm, int[] steps) {
        return whole(idx) && idx >= 0 && idx < steps.length && whole(nm)
            && nm == steps[(int)idx];
    }
    public static NDRangeTelemetry decode(byte[] data, int length, long now) {
        if (!isDedicatedPacket(data, length) || length != PACKET_SIZE) return null;
        ByteBuffer b = ByteBuffer.wrap(data, 0, length).order(ByteOrder.BIG_ENDIAN);
        b.position(4);
        if (b.getInt() != FIELD_COUNT) return null;
        float[] values = new float[FIELD_COUNT];
        for (int i = 0; i < FIELD_COUNT; i++) {
            if (b.getInt() != FIRST_ID + i) return null;
            values[i] = b.getFloat();
            if (!Float.isFinite(values[i])) return null;
        }
        if (!whole(values[4]) || values[4] < 1 || values[4] > 8) return null;
        int n = (int) values[4];
        int[] steps = new int[n];
        for (int i = 0; i < 8; i++) {
            float v = values[5+i];
            if (i >= n) { if (v != -1) return null; continue; }
            if (!whole(v) || v <= 0 || (i > 0 && v <= steps[i-1])) return null;
            steps[i] = (int)v;
        }
        boolean p = validSide(values[0], values[1], steps);
        boolean c = validSide(values[2], values[3], steps);
        if (!p && !c) return null;
        return new NDRangeTelemetry(p ? (int) values[0] : -1, p ? (int) values[1] : -1,
            c ? (int) values[2] : -1, c ? (int) values[3] : -1, steps, now);
    }
}
