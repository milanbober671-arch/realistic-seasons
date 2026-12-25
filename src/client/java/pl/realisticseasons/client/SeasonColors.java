package pl.realisticseasons.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import pl.realisticseasons.core.ColorModel;
import pl.realisticseasons.core.Noise;
import pl.realisticseasons.core.Season;
import pl.realisticseasons.network.PlayerClimatePayload;
import pl.realisticseasons.network.SeasonSyncPayload;

public final class SeasonColors {
	private SeasonColors() {
	}

	/** Colours advance once per day so neighbouring chunks always match. */
	private static float dayProgress(SeasonSyncPayload s) {
		return (s.day() - 1) / (float) Math.max(1, s.length());
	}

	public static float treeNoise(BlockPos pos) {
		return Noise.hash(Math.floorDiv(pos.getX(), 5), Math.floorDiv(pos.getY(), 9), Math.floorDiv(pos.getZ(), 5));
	}

	public static int foliage(int original, BlockPos pos) {
		SeasonSyncPayload s = ClientSeasonData.season();
		Season season = ClientSeasonData.currentSeason();
		if (s == null || season == null || pos == null || !ClientConfig.get().seasonalColors) {
			return original;
		}
		int rgb = ColorModel.foliage(original & 0xFFFFFF, season, dayProgress(s), treeNoise(pos));
		return (original & 0xFF000000) | rgb;
	}

	public static int grass(int original, BlockPos pos) {
		SeasonSyncPayload s = ClientSeasonData.season();
		Season season = ClientSeasonData.currentSeason();
		if (s == null || season == null || !ClientConfig.get().seasonalColors) {
			return original;
		}
		PlayerClimatePayload climate = ClientSeasonData.climate();
		float moisture = climate == null ? 0.6f : climate.soilMoisture();
		int rgb = ColorModel.grass(original & 0xFFFFFF, season, dayProgress(s), moisture);
		return (original & 0xFF000000) | rgb;
	}

	/** Rebuilds nearby chunk meshes so the new tint becomes visible. */
	public static void refresh(MinecraftClient client) {
		if (client.world == null || client.player == null) {
			return;
		}
		client.world.reloadColor();
		int range = client.options.getClampedViewDistance() * 16;
		BlockPos pos = client.player.getBlockPos();
		client.worldRenderer.scheduleBlockRenders(pos.getX() - range, -64, pos.getZ() - range,
				pos.getX() + range, 319, pos.getZ() + range);
	}
}
