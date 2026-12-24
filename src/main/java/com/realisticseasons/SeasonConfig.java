package com.realisticseasons;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

/** config/realisticseasons.properties */
public final class SeasonConfig {
    private static final Properties VALUES = new Properties();
    private static final String[] KEYS = {
            "snowAccumulation", "iceFreezing", "leafFall", "springFlowers", "blizzardDamage",
            "controlWeather", "summerLongDays", "cropEffects", "screenOverlay", "heatEffect"
    };

    private SeasonConfig() {}

    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("realisticseasons.properties");
        try {
            if (Files.exists(file)) {
                try (Reader reader = Files.newBufferedReader(file)) {
                    VALUES.load(reader);
                }
            }
            for (String key : KEYS) VALUES.putIfAbsent(key, "true");
            VALUES.putIfAbsent("seasonDays", Integer.toString(Season.DEFAULT_DAYS));
            try (Writer writer = Files.newBufferedWriter(file)) {
                VALUES.store(writer, "Realistic Seasons - restart after editing. seasonDays: 1-1000, other keys: true/false");
            }
        } catch (IOException e) {
            RealisticSeasons.LOGGER.warn("Could not read or write the config", e);
        }
    }

    public static int seasonDays() {
        try {
            int days = Integer.parseInt(VALUES.getProperty("seasonDays", "").trim());
            return Math.max(1, Math.min(1000, days));
        } catch (NumberFormatException e) {
            return Season.DEFAULT_DAYS;
        }
    }

    public static boolean is(String key) {
        return Boolean.parseBoolean(VALUES.getProperty(key, "true"));
    }
}
