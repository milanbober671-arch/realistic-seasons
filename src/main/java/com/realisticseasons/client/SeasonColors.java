package com.realisticseasons.client;

import com.realisticseasons.SeasonState;
import com.realisticseasons.util.Noise;

public final class SeasonColors {
    private static final int[] AUTUMN = {0xD9731A, 0xD8B322, 0xB83A20, 0x8A5A2B};

    private SeasonColors() {}

    static int mix(int from, int to, float amount) {
        float t = Math.max(0, Math.min(1, amount));
        int r = Math.round(((from >> 16) & 255) + (((to >> 16) & 255) - ((from >> 16) & 255)) * t);
        int g = Math.round(((from >> 8) & 255) + (((to >> 8) & 255) - ((from >> 8) & 255)) * t);
        int b = Math.round((from & 255) + ((to & 255) - (from & 255)) * t);
        return (from & 0xFF000000) | (r << 16) | (g << 8) | b;
    }

    public static int grass(int base) {
        float p = SeasonState.progress();
        return switch (SeasonState.season()) {
            case SPRING -> mix(mix(base, 0x8F8F66, 0.5F * (1 - p)), 0x6FD33F, 0.45F * p);
            case SUMMER -> mix(base, 0x5CB52A, 0.40F);
            case AUTUMN -> mix(base, 0xB8913C, 0.35F + 0.45F * p);
            case WINTER -> mix(base, 0xA9B3A2, 0.65F);
        };
    }

    public static int foliage(int base) {
        float p = SeasonState.progress();
        return switch (SeasonState.season()) {
            case SPRING -> mix(mix(base, 0x7D7A55, 0.6F * (1 - p)), 0x7ED348, 0.45F * p);
            case SUMMER -> mix(base, 0x2F8F1E, 0.45F);
            case AUTUMN -> mix(base, 0xC8701E, 0.45F + 0.45F * p);
            case WINTER -> mix(base, 0xAFC0BB, 0.65F);
        };
    }

    public static int water(int base) {
        return switch (SeasonState.season()) {
            case SUMMER -> mix(base, 0x20C4D8, 0.40F);
            case AUTUMN -> mix(base, 0x4A6478, 0.30F);
            case WINTER -> mix(base, 0x39388F, 0.35F);
            default -> base;
        };
    }

    /** Autumn leaves: patches of orange, yellow, red and brown, tree sized. */
    static int autumnLeaves(int base, int x, int z) {
        float n = Noise.value(x, z, 5) * 0.75F + Noise.value(x + 137, z + 71, 2) * 0.25F;
        int index = Math.min(AUTUMN.length - 1, Math.max(0, (int) ((n - 0.2F) / 0.6F * AUTUMN.length)));
        return mix(base, AUTUMN[index], 0.55F + 0.4F * SeasonState.progress());
    }
}
