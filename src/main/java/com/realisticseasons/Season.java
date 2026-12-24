package com.realisticseasons;

public enum Season {
    SPRING("spring", 6, 18),
    SUMMER("summer", 22, 28),
    AUTUMN("autumn", 17, 4),
    WINTER("winter", -2, -9);

    public static final int DEFAULT_DAYS = 7;
    public static final long DAY_TICKS = 24000L;

    public final String id;
    private final int startTemp;
    private final int endTemp;

    Season(String id, int startTemp, int endTemp) {
        this.id = id;
        this.startTemp = startTemp;
        this.endTemp = endTemp;
    }

    public Season next() {
        return values()[(ordinal() + 1) % values().length];
    }

    /** Base air temperature in Celsius on the given day of a season that lasts {@code days}. */
    public float temperature(int day, int days) {
        float progress = days <= 1 ? 0 : (day - 1) / (float) (days - 1);
        return startTemp + (endTemp - startTemp) * progress;
    }

    public String translationKey() {
        return "season.realisticseasons." + id;
    }

    public static Season byOrdinal(int i) {
        return values()[Math.floorMod(i, values().length)];
    }
}
