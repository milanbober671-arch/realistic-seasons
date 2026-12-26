package pl.realisticseasons.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import pl.realisticseasons.config.ConfigManager;
import pl.realisticseasons.core.ClimateType;
import pl.realisticseasons.core.SeasonCalendar;
import pl.realisticseasons.core.Weather;
import pl.realisticseasons.world.SeasonState;

public final class ModNetworking {
	private ModNetworking() {
	}

	public static void registerPayloads() {
		PayloadTypeRegistry.playS2C().register(SeasonSyncPayload.ID, SeasonSyncPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(PlayerClimatePayload.ID, PlayerClimatePayload.CODEC);
	}

	public static void send(ServerPlayerEntity player, SeasonState state, SeasonCalendar.SeasonDate date, long day) {
		if (ServerPlayNetworking.canSend(player, SeasonSyncPayload.ID)) {
			ServerPlayNetworking.send(player, new SeasonSyncPayload(date.season().ordinal(), date.day(), date.length(),
					date.ticksRemaining(), date.progress(), day, state.weather.ordinal(), state.wind, state.windAngle,
					ConfigManager.get().lengths()));
		}
	}

	public static void send(ServerPlayerEntity player, float ambient, float body, Weather local, ClimateType climate,
			float soilMoisture) {
		if (ServerPlayNetworking.canSend(player, PlayerClimatePayload.ID)) {
			ServerPlayNetworking.send(player, new PlayerClimatePayload(ambient, body, local.ordinal(), climate.ordinal(), soilMoisture));
		}
	}
}
