package pl.realisticseasons.world;

import java.util.Arrays;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import pl.realisticseasons.ClimateContext;
import pl.realisticseasons.config.ConfigManager;
import pl.realisticseasons.core.ClimateType;
import pl.realisticseasons.core.GroundModel;
import pl.realisticseasons.core.Season;
import pl.realisticseasons.core.SeasonCalendar;
import pl.realisticseasons.core.SeasonConfig;
import pl.realisticseasons.core.TemperatureModel;
import pl.realisticseasons.core.Weather;
import pl.realisticseasons.network.ModNetworking;
import pl.realisticseasons.player.PlayerClimate;

/** Server side orchestrator, ticked once per server tick. */
public final class SeasonManager {
	private static final int GROUND_INTERVAL = 100;

	private static SeasonState state;
	private static Season lastSeason;
	private static int ticks;

	private SeasonManager() {
	}

	public static void start(MinecraftServer server) {
		ServerWorld overworld = server.getOverworld();
		state = SeasonState.get(overworld);
		SeasonConfig config = ConfigManager.get();
		long time = overworld.getTimeOfDay();
		if (state.position < 0) {
			state.position = SeasonCalendar.startOf(Season.fromKey(config.startingSeason, Season.SPRING), config.lengths())
					+ Math.floorMod(time, SeasonCalendar.TICKS_PER_DAY);
			state.lastTimeOfDay = time;
			state.markDirty();
		} else if (state.lengths.size() == 4) {
			// The config file may have changed since this world was last open.
			int[] saved = state.lengths.stream().mapToInt(Integer::intValue).toArray();
			state.position = SeasonCalendar.remap(state.position, saved, config.lengths());
		}
		remember(config.lengths());
		lastSeason = date().season();
		ticks = 0;
		publish(overworld);
	}

	public static void stop(MinecraftServer server) {
		state = null;
		ClimateContext.set(null);
	}

	public static SeasonState state() {
		return state;
	}

	public static SeasonCalendar.SeasonDate date() {
		return SeasonCalendar.at(state.position, ConfigManager.get().lengths());
	}

	public static void tick(MinecraftServer server) {
		if (state == null) {
			return;
		}
		ServerWorld overworld = server.getOverworld();
		SeasonConfig config = ConfigManager.get();
		long time = overworld.getTimeOfDay();
		state.position += SeasonCalendar.advance(state.lastTimeOfDay, time);
		state.lastTimeOfDay = time;
		ticks++;

		SeasonCalendar.SeasonDate date = date();
		if (date.season() != lastSeason) {
			lastSeason = date.season();
			server.getPlayerManager().broadcast(Text.translatable("message.realisticseasons.season_started",
					Text.translatable("season.realisticseasons." + lastSeason.key())), false);
			state.weatherTicks = 0;
		}
		publish(overworld);

		if (ticks % 20 == 0) {
			WeatherController.update(overworld, state, date.season(), config);
			PlayerClimate.update(server, state, date, config);
			for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
				sync(player);
			}
			state.markDirty();
		}
		if (ticks % GROUND_INTERVAL == 0) {
			updateGround(date, time, config);
		}
		SurfaceSimulator.tick(overworld, state, date, config);
	}

	private static void updateGround(SeasonCalendar.SeasonDate date, long time, SeasonConfig config) {
		double seconds = GROUND_INTERVAL / 20.0;
		for (ClimateType climate : ClimateType.values()) {
			int i = climate.ordinal();
			float temperature = TemperatureModel.ambient(climate, date.season(), date.progress(), time, 64,
					state.weather, day());
			Weather local = state.weather.localise(date.season(), temperature, climate);
			state.snowDepth[i] = config.snowAccumulation
					? GroundModel.snowDepth(state.snowDepth[i], local, temperature, config.maxSnowLayers, seconds)
					: 0;
			state.soilMoisture[i] = config.soilMoisture
					? GroundModel.soilMoisture(state.soilMoisture[i], local, temperature, state.wind, seconds)
					: 0.6f;
		}
		if (state.wind > 0.4f) {
			// Drifts migrate downwind.
			state.driftX += (float) Math.cos(state.windAngle) * state.wind * 0.4f;
			state.driftZ += (float) Math.sin(state.windAngle) * state.wind * 0.4f;
		}
	}

	public static long day() {
		return Math.floorDiv(state.position, SeasonCalendar.TICKS_PER_DAY);
	}

	private static void publish(ServerWorld overworld) {
		SeasonCalendar.SeasonDate date = date();
		ClimateContext.set(new ClimateContext.Snapshot(date.season(), date.progress(), day(),
				overworld.getTimeOfDay(), state.weather));
	}

	public static void setSeason(MinecraftServer server, Season season) {
		ServerWorld overworld = server.getOverworld();
		state.position = SeasonCalendar.jumpTo(state.position, season, ConfigManager.get().lengths(),
				overworld.getTimeOfDay());
		// Give the ground the look of the new season straight away.
		for (ClimateType climate : ClimateType.values()) {
			float mean = climate.seasonalMean(season);
			state.snowDepth[climate.ordinal()] = season == Season.WINTER && mean < 0 ? 2 : 0;
		}
		lastSeason = season;
		state.weatherTicks = 0;
		state.markDirty();
		publish(overworld);
		server.getPlayerManager().getPlayerList().forEach(SeasonManager::sync);
	}

	private static void remember(int[] lengths) {
		state.lengths = List.of(lengths[0], lengths[1], lengths[2], lengths[3]);
		state.markDirty();
	}

	/** Changes one season, or all of them when {@code only} is null, and saves the config. */
	public static boolean setLength(MinecraftServer server, Season only, int days) {
		int[] before = ConfigManager.get().lengths();
		for (Season season : Season.values()) {
			if (only == null || season == only) {
				ConfigManager.get().setLength(season, days);
			}
		}
		boolean saved = ConfigManager.save();
		applyLengths(server, before);
		return saved;
	}

	/** Keeps the current season and day when the lengths change under the calendar. */
	public static void applyLengths(MinecraftServer server, int[] before) {
		int[] after = ConfigManager.get().lengths();
		if (state == null || Arrays.equals(before, after)) {
			return;
		}
		state.position = SeasonCalendar.remap(state.position, before, after);
		remember(after);
		publish(server.getOverworld());
		server.getPlayerManager().getPlayerList().forEach(SeasonManager::sync);
	}

	public static void skipDays(MinecraftServer server, int days) {
		state.position += days * SeasonCalendar.TICKS_PER_DAY;
		state.markDirty();
		publish(server.getOverworld());
		server.getPlayerManager().getPlayerList().forEach(SeasonManager::sync);
	}

	public static void sync(ServerPlayerEntity player) {
		if (state != null) {
			ModNetworking.send(player, state, date(), day());
		}
	}
}
