package pl.realisticseasons.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import pl.realisticseasons.RealisticSeasons;

/** Per player display settings: config/realisticseasons-client.json. */
public final class ClientConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static ClientConfig instance = new ClientConfig();

	public boolean hudEnabled = true;
	/** Position as a fraction of the free screen space: 0 left/top, 1 right/bottom. */
	public float hudX = 0.01f;
	public float hudY = 0.02f;
	public float hudScale = 1.0f;
	/** 0 off, 1 low, 2 medium, 3 high. */
	public int effectQuality = 2;
	public boolean ambientSounds = true;
	public float ambientVolume = 0.8f;
	public boolean seasonalColors = true;
	public boolean weatherFog = true;
	public boolean footprints = true;
	public boolean temperatureOverlay = true;

	public static ClientConfig get() {
		return instance;
	}

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("realisticseasons-client.json");
	}

	public static void load() {
		try {
			if (Files.exists(path())) {
				try (Reader reader = Files.newBufferedReader(path())) {
					ClientConfig loaded = GSON.fromJson(reader, ClientConfig.class);
					if (loaded != null) {
						instance = loaded;
					}
				}
			}
		} catch (IOException | RuntimeException e) {
			RealisticSeasons.LOGGER.error("Could not load client settings", e);
		}
		instance.sanitize();
		save();
	}

	public static void save() {
		try {
			Files.createDirectories(path().getParent());
			Files.writeString(path(), GSON.toJson(instance));
		} catch (IOException e) {
			RealisticSeasons.LOGGER.error("Could not save client settings", e);
		}
	}

	public void sanitize() {
		hudX = Math.max(0, Math.min(1, hudX));
		hudY = Math.max(0, Math.min(1, hudY));
		hudScale = Math.max(0.5f, Math.min(2.0f, hudScale));
		effectQuality = Math.max(0, Math.min(3, effectQuality));
		ambientVolume = Math.max(0, Math.min(1, ambientVolume));
	}
}
