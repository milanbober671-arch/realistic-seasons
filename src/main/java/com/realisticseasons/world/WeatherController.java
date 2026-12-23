package com.realisticseasons.world;

import com.realisticseasons.SeasonConfig;
import com.realisticseasons.SeasonState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.gamerules.GameRules;

/** Rolls new weather every quarter of a day with per-season odds. */
public final class WeatherController {
    private static final int PERIOD = 6000;
    private static int timer;

    private WeatherController() {}

    public static void tick(ServerLevel level) {
        if (++timer >= PERIOD) roll(level);
    }

    public static void roll(ServerLevel level) {
        timer = 0;
        if (!SeasonConfig.is("controlWeather") || !level.getGameRules().get(GameRules.ADVANCE_WEATHER)) return;

        float wet;
        float storm;
        switch (SeasonState.season()) {
            case SPRING -> { wet = 0.45F; storm = 0.20F; }
            case SUMMER -> { wet = 0.15F; storm = 0.60F; }
            case AUTUMN -> { wet = 0.50F; storm = 0.08F; }
            default -> { wet = 0.45F; storm = 0.30F; }   // winter storm = blizzard
        }
        RandomSource random = level.getRandom();
        if (random.nextFloat() < wet) {
            level.setWeatherParameters(0, PERIOD + 1000, true, random.nextFloat() < storm);
        } else {
            level.setWeatherParameters(PERIOD + 1000, 0, false, false);
        }
    }
}
