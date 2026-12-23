package com.realisticseasons.util;

/** Small deterministic value noise, used for uneven snow and patchy autumn colours. */
public final class Noise {
    private Noise() {}

    public static float hash(int x, int z) {
        int h = x * 374761393 + z * 668265263;
        h = (h ^ (h >>> 13)) * 1274126177;
        h ^= h >>> 16;
        return (h & 0x7fffffff) / (float) Integer.MAX_VALUE;
    }

    /** Smooth noise in 0..1. */
    public static float value(int x, int z, int scale) {
        int x0 = Math.floorDiv(x, scale);
        int z0 = Math.floorDiv(z, scale);
        float fx = Math.floorMod(x, scale) / (float) scale;
        float fz = Math.floorMod(z, scale) / (float) scale;
        fx = fx * fx * (3 - 2 * fx);
        fz = fz * fz * (3 - 2 * fz);
        float a = hash(x0, z0) + (hash(x0 + 1, z0) - hash(x0, z0)) * fx;
        float b = hash(x0, z0 + 1) + (hash(x0 + 1, z0 + 1) - hash(x0, z0 + 1)) * fx;
        return a + (b - a) * fz;
    }

    /** Snow layers (0..8) wanted at a column for a given average depth: hills and hollows. */
    public static int snowTarget(int x, int z, float depth) {
        if (depth <= 0) return 0;
        float drift = value(x, z, 7);
        float grain = value(x + 911, z - 357, 3);
        float layers = depth * (0.25F + 1.3F * drift * drift + 0.5F * grain);
        return Math.max(1, Math.min(8, Math.round(layers)));
    }
}
