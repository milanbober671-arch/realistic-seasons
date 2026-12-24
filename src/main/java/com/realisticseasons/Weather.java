package com.realisticseasons;

/** What the sky is doing where a player stands. The order matches the HUD icon strip. */
public enum Weather {
    CLEAR, CLOUDY, RAIN, STORM, SNOW, BLIZZARD, HEATWAVE, NONE;

    public String translationKey() {
        return "weather.realisticseasons." + name().toLowerCase(java.util.Locale.ROOT);
    }

    public static Weather byOrdinal(int i) {
        return i >= 0 && i < values().length ? values()[i] : NONE;
    }
}
