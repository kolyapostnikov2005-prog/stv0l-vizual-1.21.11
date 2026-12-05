/*
 * Decompiled with CFR 0.152.
 */
package com.example;

public final class TpsTracker {
    private static final float[] SAMPLES = new float[16];
    private static int sampleIndex = 0;
    private static int sampleCount = 0;
    private static long lastPacketMs = -1L;

    private TpsTracker() {
    }

    public static void reset() {
        sampleIndex = 0;
        sampleCount = 0;
        lastPacketMs = -1L;
    }

    public static void onTimePacket() {
        long elapsedMs;
        long now = System.currentTimeMillis();
        if (lastPacketMs > 0L && (elapsedMs = now - lastPacketMs) >= 300L && elapsedMs <= 15000L) {
            float tps;
            TpsTracker.SAMPLES[TpsTracker.sampleIndex] = tps = Math.max(0.5f, Math.min(20.0f, 20.0f / ((float)elapsedMs / 1000.0f)));
            sampleIndex = (sampleIndex + 1) % SAMPLES.length;
            if (sampleCount < SAMPLES.length) {
                ++sampleCount;
            }
        }
        lastPacketMs = now;
    }

    public static float getTps() {
        if (sampleCount == 0) {
            return 20.0f;
        }
        float sum = 0.0f;
        for (int i = 0; i < sampleCount; ++i) {
            sum += SAMPLES[i];
        }
        return sum / (float)sampleCount;
    }
}

