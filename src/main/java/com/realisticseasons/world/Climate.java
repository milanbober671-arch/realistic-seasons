package com.realisticseasons.world;

import com.realisticseasons.Season;
import com.realisticseasons.SeasonData;
import com.realisticseasons.SeasonConfig;
import com.realisticseasons.Weather;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;

/** Air temperature and weather at a position, computed on the server. */
public final class Climate {
    private Climate() {}

    public static int temperature(ServerLevel level, BlockPos pos) {
        if (level.dimension() == Level.NETHER) return 45;
        if (level.dimension() != Level.OVERWORLD) return 0;
        SeasonData data = SeasonData.get(level.getServer());
        Biome biome = level.getBiome(pos).value();

        float t = data.season().temperature(data.day(), SeasonConfig.seasonDays());
        t += (biome.getBaseTemperature() - 0.8F) * 15.0F;                 // biome
        t -= Math.max(0, pos.getY() - level.getSeaLevel()) * 0.08F;      // altitude
        // Warmest at dayTime 8000 (14:00), coldest at 20000 (02:00).
        double angle = (Math.floorMod(level.getDayTime(), Season.DAY_TICKS) - 8000) * 2 * Math.PI / Season.DAY_TICKS;
        t += (float) (5 * Math.cos(angle));
        t -= level.getRainLevel(1) * 3 + level.getThunderLevel(1) * 2;    // weather

        // Without sky light the air settles towards a steady cave temperature.
        float open = level.getBrightness(LightLayer.SKY, pos) / 15.0F;
        t = 10 + (t - 10) * open;
        // Torches, fires and lava nearby.
        t += Math.max(0, level.getBrightness(LightLayer.BLOCK, pos) - 9) * 1.2F;
        return Math.round(t);
    }

    public static Weather weather(ServerLevel level, BlockPos pos, int temperature) {
        if (level.dimension() != Level.OVERWORLD) return Weather.NONE;
        SeasonData data = SeasonData.get(level.getServer());
        if (level.getRainLevel(1) > 0.2F) {
            Biome.Precipitation kind = level.getBiome(pos).value().getPrecipitationAt(pos, level.getSeaLevel());
            boolean thunder = level.getThunderLevel(1) > 0.2F;
            return switch (kind) {
                case RAIN -> thunder ? Weather.STORM : Weather.RAIN;
                case SNOW -> thunder && data.season() == Season.WINTER ? Weather.BLIZZARD : Weather.SNOW;
                case NONE -> Weather.CLOUDY;
            };
        }
        if (data.season() == Season.SUMMER && temperature >= 30) return Weather.HEATWAVE;
        return level.getRainLevel(1) > 0.01F ? Weather.CLOUDY : Weather.CLEAR;
    }
}
