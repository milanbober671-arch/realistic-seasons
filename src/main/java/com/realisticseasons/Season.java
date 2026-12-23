package com.realisticseasons;

public enum Season {
    SPRING("spring", 6, 18),
    SUMMER("summer", 22, 28),
    AUTUMN("autumn", 17, 4),
    WINTER("winter", -2, -9);

    public static final int DAYS = 7;
    public static final long DAY_TICKS = 24000L;
    public static final long LENGTH = DAYS * DAY_TICKS;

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

    /** Flavour temperature in Celsius; day is 1..7. */
    public int temperature(int day) {
        return Math.round(startTemp + (endTemp - startTemp) * ((day - 1) / (float) (DAYS - 1)));
    }

    public String translationKey() {
        return "season.realisticseasons." + id;
    }

    public static Season byOrdinal(int i) {
        return values()[Math.floorMod(i, values().length)];
    }
}
