package pl.realisticseasons.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import pl.realisticseasons.RealisticSeasons;
import pl.realisticseasons.core.SeasonConfig;

public final class ConfigManager {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static volatile SeasonConfig config = new SeasonConfig();

	private ConfigManager() {
	}

	public static SeasonConfig get() {
		return config;
	}

	/** Returns false (keeping the previous settings) if the file is malformed. */
	public static boolean load() {
		Path path = FabricLoader.getInstance().getConfigDir().resolve("realisticseasons.json");
		try {
			if (Files.exists(path)) {
				try (Reader reader = Files.newBufferedReader(path)) {
					SeasonConfig loaded = GSON.fromJson(reader, SeasonConfig.class);
					config = loaded == null ? new SeasonConfig() : loaded.sanitize();
				}
			}
			write(path);
			return true;
		} catch (IOException | RuntimeException e) {
			RealisticSeasons.LOGGER.error("Could not load {}", path, e);
			return false;
		}
	}

	/** Writes settings changed in the game. */
	public static boolean save() {
		Path path = FabricLoader.getInstance().getConfigDir().resolve("realisticseasons.json");
		try {
			write(path);
			return true;
		} catch (IOException | RuntimeException e) {
			RealisticSeasons.LOGGER.error("Could not save {}", path, e);
			return false;
		}
	}

	private static void write(Path path) throws IOException {
		Files.createDirectories(path.getParent());
		Files.writeString(path, GSON.toJson(config));
	}
}
