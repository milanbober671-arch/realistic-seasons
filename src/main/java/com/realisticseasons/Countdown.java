package com.realisticseasons;

/** Converts world time left in a season into server ticks. */
public final class Countdown {
    private static final long HALF = Season.DAY_TICKS / 2;

    private Countdown() {}

    /**
     * With long summer days, SeasonManager makes daytime take 5/4 as long and night 4/5 as long,
     * so the wall-clock countdown has to follow the same rates.
     */
    public static long realTicks(long dayTime, long worldTicks, boolean longSummerDays) {
        if (!longSummerDays) return worldTicks;
        long real = (worldTicks / Season.DAY_TICKS) * (HALF * 5 / 4 + HALF * 4 / 5);
        long left = worldTicks % Season.DAY_TICKS;
        long time = Math.floorMod(dayTime, Season.DAY_TICKS);
        while (left > 0) {
            boolean daytime = time < HALF;
            long step = Math.min(left, (daytime ? HALF : Season.DAY_TICKS) - time);
            real += daytime ? step * 5 / 4 : step * 4 / 5;
            left -= step;
            time = (time + step) % Season.DAY_TICKS;
        }
        return real;
    }

    /** "4:05:09" or "07:30" of real time. */
    public static String clock(long serverTicks) {
        long seconds = serverTicks / 20;
        long h = seconds / 3600;
        long m = seconds / 60 % 60;
        long s = seconds % 60;
        return h > 0 ? String.format("%d:%02d:%02d", h, m, s) : String.format("%02d:%02d", m, s);
    }

    /** In-game hours and minutes left over after whole days. */
    public static String gameClock(long worldTicks) {
        long rest = worldTicks % Season.DAY_TICKS;
        return String.format("%02d:%02d", rest / 1000, rest % 1000 * 60 / 1000);
    }
}
