package com.realisticseasons;

/** Current season as seen by this JVM. Written by the server, and on a remote client by the sync packet. */
public final class SeasonState {
    private static volatile Season season = Season.SPRING;
    private static volatile int day = 1;

    private SeasonState() {}

    public static Season season() { return season; }
    public static int day() { return day; }

    /** 0 on the first day of a season, 1 on the last. */
    public static float progress() { return (day - 1) / (float) (Season.DAYS - 1); }

    public static void set(Season newSeason, int newDay) {
        season = newSeason;
        day = newDay;
    }
}
