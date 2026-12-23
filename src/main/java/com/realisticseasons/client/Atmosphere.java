package com.realisticseasons.client;

import com.realisticseasons.Season;
import com.realisticseasons.SeasonState;
import net.minecraft.client.Minecraft;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;

public final class Atmosphere {
    /** 0 = no blizzard, 1 = full blizzard in the open. Smoothed every client tick. */
    static volatile float blizzard;

    private Atmosphere() {}

    public static Object apply(Object attribute, Object value) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.level.dimension() != Level.OVERWORLD) return value;
        Season season = SeasonState.season();
        float storm = blizzard;

        if (value instanceof Float distance) {
            if (attribute == EnvironmentAttributes.FOG_END_DISTANCE && storm > 0.01F) {
                return distance + (Math.min(distance, 32.0F) - distance) * storm;
            }
            if (attribute == EnvironmentAttributes.FOG_START_DISTANCE && storm > 0.01F) {
                return distance + (Math.min(distance, 0.0F) - distance) * storm;
            }
        } else if (value instanceof Integer color) {
            if (attribute == EnvironmentAttributes.FOG_COLOR) {
                if (storm > 0.01F) return SeasonColors.mix(color, 0xDDE4EC, 0.85F * storm);
                if (season == Season.AUTUMN) return SeasonColors.mix(color, 0xC9B49A, 0.20F);
            }
            if (attribute == EnvironmentAttributes.SKY_COLOR) {
                if (storm > 0.01F) return SeasonColors.mix(color, 0xB9C2CC, 0.8F * storm);
                if (season == Season.WINTER) return SeasonColors.mix(color, 0xB8CBE0, 0.25F);
                if (season == Season.AUTUMN) return SeasonColors.mix(color, 0x9FA9B8, 0.20F);
            }
            if (attribute == EnvironmentAttributes.WATER_FOG_COLOR && season == Season.SUMMER) {
                return SeasonColors.mix(color, 0x0E7C8C, 0.45F);
            }
        }
        return value;
    }
}
