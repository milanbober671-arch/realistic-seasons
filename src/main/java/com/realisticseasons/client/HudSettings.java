package com.realisticseasons.client;

import com.realisticseasons.RealisticSeasons;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

/** Per-player HUD preferences, config/realisticseasons-hud.properties. */
final class HudSettings {
    static boolean enabled = true;
    static boolean animations = true;
    static float scale = 1.0F;
    /** Position as a fraction of the free screen space, so it survives window resizing. */
    static float x = 0.0F;
    static float y = 0.0F;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("realisticseasons-hud.properties");

    private HudSettings() {}

    static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (Reader reader = Files.newBufferedReader(FILE)) {
            p.load(reader);
            enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
            animations = Boolean.parseBoolean(p.getProperty("animations", "true"));
            setScale(Float.parseFloat(p.getProperty("scale", "1")));
            move(Float.parseFloat(p.getProperty("x", "0")), Float.parseFloat(p.getProperty("y", "0")));
        } catch (IOException | NumberFormatException e) {
            RealisticSeasons.LOGGER.warn("Could not read the HUD settings", e);
        }
    }

    static void save() {
        Properties p = new Properties();
        p.setProperty("enabled", Boolean.toString(enabled));
        p.setProperty("animations", Boolean.toString(animations));
        p.setProperty("scale", Float.toString(scale));
        p.setProperty("x", Float.toString(x));
        p.setProperty("y", Float.toString(y));
        try (Writer writer = Files.newBufferedWriter(FILE)) {
            p.store(writer, "Realistic Seasons HUD");
        } catch (IOException e) {
            RealisticSeasons.LOGGER.warn("Could not save the HUD settings", e);
        }
    }

    static void setScale(float value) {
        scale = Math.max(0.5F, Math.min(2.0F, Math.round(value * 20) / 20.0F));
    }

    static void move(float newX, float newY) {
        x = Math.max(0, Math.min(1, newX));
        y = Math.max(0, Math.min(1, newY));
    }
}
