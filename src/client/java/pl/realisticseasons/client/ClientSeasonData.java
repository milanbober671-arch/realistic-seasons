package pl.realisticseasons.client;

import net.minecraft.client.MinecraftClient;
import pl.realisticseasons.ClimateContext;
import pl.realisticseasons.core.Season;
import pl.realisticseasons.core.Weather;
import pl.realisticseasons.network.PlayerClimatePayload;
import pl.realisticseasons.network.SeasonSyncPayload;

/** Latest state received from the server. Fields are read by chunk builder threads. */
public final class ClientSeasonData {
	private static volatile SeasonSyncPayload season;
	private static volatile PlayerClimatePayload climate;

	private ClientSeasonData() {
	}

	public static SeasonSyncPayload season() {
		return season;
	}

	public static PlayerClimatePayload climate() {
		return climate;
	}

	public static Season currentSeason() {
		SeasonSyncPayload s = season;
		return s == null ? null : Season.values()[s.season() % 4];
	}

	/** Weather as experienced where the player stands. */
	public static Weather localWeather() {
		PlayerClimatePayload c = climate;
		return c == null ? Weather.CLEAR : Weather.byId(c.weather());
	}

	static void accept(SeasonSyncPayload payload, MinecraftClient client) {
		SeasonSyncPayload previous = season;
		season = payload;
		// In singleplayer the integrated server publishes the climate itself.
		if (!client.isInSingleplayer() && client.world != null) {
			ClimateContext.set(new ClimateContext.Snapshot(Season.values()[payload.season() % 4], payload.progress(),
					payload.totalDay(), client.world.getTimeOfDay(), Weather.byId(payload.weather())));
		}
		if (previous == null || previous.day() != payload.day() || previous.season() != payload.season()) {
			SeasonColors.refresh(client);
		}
	}

	static void accept(PlayerClimatePayload payload) {
		climate = payload;
	}

	static void reset(MinecraftClient client) {
		season = null;
		climate = null;
		if (!client.isInSingleplayer()) {
			ClimateContext.set(null);
		}
	}
}
