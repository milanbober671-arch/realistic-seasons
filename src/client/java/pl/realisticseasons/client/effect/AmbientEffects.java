package pl.realisticseasons.client.effect;

import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import pl.realisticseasons.block.FallenLeavesBlock;
import pl.realisticseasons.client.ClientConfig;
import pl.realisticseasons.client.ClientSeasonData;
import pl.realisticseasons.core.Season;
import pl.realisticseasons.core.Weather;
import pl.realisticseasons.network.PlayerClimatePayload;
import pl.realisticseasons.network.SeasonSyncPayload;
import pl.realisticseasons.registry.ModBlocks;
import pl.realisticseasons.registry.ModParticles;

/** Spawns decorative particles around the player only; nothing here is an entity. */
public final class AmbientEffects {
	private static float fogStrength;
	private static float fogDistance = 64;

	private AmbientEffects() {
	}

	/** 0 when the air is clear, 1 when the weather fog is fully in. */
	public static float fogStrength() {
		return ClientConfig.get().weatherFog ? fogStrength : 0;
	}

	public static float fogDistance() {
		return fogDistance;
	}

	public static void tick(MinecraftClient client) {
		ClientWorld world = client.world;
		SeasonSyncPayload sync = ClientSeasonData.season();
		PlayerClimatePayload climate = ClientSeasonData.climate();
		Season season = ClientSeasonData.currentSeason();
		BlockPos centre = client.player.getBlockPos();
		if (sync == null || climate == null || season == null || world.getRegistryKey() != net.minecraft.world.World.OVERWORLD) {
			fogStrength = 0;
			return;
		}
		Weather weather = ClientSeasonData.localWeather();
		updateFog(weather, world.isSkyVisible(centre.up()));

		int quality = ClientConfig.get().effectQuality;
		if (quality == 0) {
			return;
		}
		Random random = world.getRandom();
		double windX = Math.cos(sync.windAngle()) * sync.wind();
		double windZ = Math.sin(sync.windAngle()) * sync.wind();

		foliage(world, centre, season, weather, sync, windX, windZ, quality, random);

		// A windy winter day blows a little loose snow around.
		int gusts = weather == Weather.BLIZZARD ? 14 : weather == Weather.WIND && season == Season.WINTER ? 3 : 0;
		if (gusts > 0) {
			for (int i = 0; i < quality * gusts; i++) {
				double x = centre.getX() + random.nextDouble() * 24 - 12 - windX * 8;
				double y = centre.getY() + random.nextDouble() * 7 - 1;
				double z = centre.getZ() + random.nextDouble() * 24 - 12 - windZ * 8;
				if (world.isSkyVisible(BlockPos.ofFloored(x, y, z))) {
					world.addParticleClient(ModParticles.SNOW_GUST, x, y, z, windX * 0.55, -0.05, windZ * 0.55);
				}
			}
		} else if (weather == Weather.HAIL) {
			for (int i = 0; i < quality * 7; i++) {
				double x = centre.getX() + random.nextDouble() * 20 - 10;
				double y = centre.getY() + 8 + random.nextDouble() * 4;
				double z = centre.getZ() + random.nextDouble() * 20 - 10;
				if (world.isSkyVisible(BlockPos.ofFloored(x, y - 7, z))) {
					world.addParticleClient(ModParticles.HAIL, x, y, z, windX * 0.1, -0.6, windZ * 0.1);
				}
			}
		} else if (weather == Weather.HEATWAVE && climate.ambient() > 28) {
			for (int i = 0; i < quality; i++) {
				BlockPos ground = surface(world, centre, 5, 18, random);
				if (ground != null) {
					world.addParticleClient(ModParticles.HEAT_HAZE, ground.getX() + 0.5, ground.getY() + 0.4,
							ground.getZ() + 0.5, 0, 0.012, 0);
				}
			}
		}
		insects(world, centre, season, weather, climate, quality, random);
	}

	private static void updateFog(Weather weather, boolean outdoors) {
		float strength = 0;
		float distance = fogDistance;
		switch (weather) {
			case BLIZZARD -> {
				strength = 1;
				distance = 26;
			}
			case FOG -> {
				strength = 1;
				distance = 42;
			}
			case DOWNPOUR, THUNDERSTORM -> {
				strength = 0.6f;
				distance = 80;
			}
			case SNOW, HAIL, FREEZING_RAIN -> {
				strength = 0.5f;
				distance = 96;
			}
			default -> {
			}
		}
		if (!outdoors) {
			strength *= 0.3f;
		}
		fogStrength += Math.max(-0.008f, Math.min(0.008f, strength - fogStrength));
		fogDistance += Math.max(-1f, Math.min(1f, distance - fogDistance));
	}

	private static void foliage(ClientWorld world, BlockPos centre, Season season, Weather weather, SeasonSyncPayload sync,
			double windX, double windZ, int quality, Random random) {
		float rate = switch (season) {
			case AUTUMN -> 0.35f;
			case SPRING, SUMMER -> 0.015f;
			case WINTER -> 0;
		};
		if (weather == Weather.WIND && season != Season.WINTER) {
			rate = Math.max(rate, 0.12f); // strong wind tears leaves off in any season
		}
		rate *= 0.5f + sync.wind();
		for (int i = 0; i < quality * 60; i++) {
			BlockPos pos = centre.add(random.nextInt(33) - 16, random.nextInt(17) - 4, random.nextInt(33) - 16);
			var state = world.getBlockState(pos);
			if (state.isIn(BlockTags.LEAVES)) {
				if (random.nextFloat() < rate && world.getBlockState(pos.down()).isAir()) {
					world.addParticleClient(ModParticles.FALLING_LEAF, pos.getX() + random.nextDouble(), pos.getY() - 0.05,
							pos.getZ() + random.nextDouble(), windX * 0.05, -0.01, windZ * 0.05);
				}
			} else if (sync.wind() > 0.55f && state.isOf(ModBlocks.FALLEN_LEAVES)
					&& random.nextFloat() < sync.wind() * 0.2f * state.get(FallenLeavesBlock.LAYERS)) {
				// Gusts lift litter off the ground.
				world.addParticleClient(ModParticles.FALLING_LEAF, pos.getX() + random.nextDouble(), pos.getY() + 0.3,
						pos.getZ() + random.nextDouble(), windX * 0.2, 0.09, windZ * 0.2);
			}
		}
	}

	private static void insects(ClientWorld world, BlockPos centre, Season season, Weather weather,
			PlayerClimatePayload climate, int quality, Random random) {
		if (season != Season.SPRING && season != Season.SUMMER || climate.ambient() < 10
				|| weather != Weather.CLEAR && weather != Weather.CLOUDY && weather != Weather.HEATWAVE) {
			return;
		}
		long time = Math.floorMod(world.getTimeOfDay(), 24000L);
		BlockPos ground = surface(world, centre, 3, 16, random);
		if (ground == null) {
			return;
		}
		if (time > 1000 && time < 11000) {
			if (random.nextInt(60 / quality) == 0 && world.getBlockState(ground.down()).isOf(Blocks.GRASS_BLOCK)) {
				world.addParticleClient(ModParticles.BUTTERFLY, ground.getX() + 0.5, ground.getY() + 1.0,
						ground.getZ() + 0.5, 0, 0, 0);
			}
		} else if (season == Season.SUMMER && time > 12500 && time < 18000 && random.nextInt(12 / quality) == 0) {
			world.addParticleClient(ParticleTypes.FIREFLY, ground.getX() + 0.5, ground.getY() + 1.2,
					ground.getZ() + 0.5, 0, 0, 0);
		}
	}

	private static BlockPos surface(ClientWorld world, BlockPos centre, int min, int max, Random random) {
		double angle = random.nextDouble() * Math.PI * 2;
		double distance = min + random.nextDouble() * (max - min);
		BlockPos pos = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING,
				centre.add((int) (Math.cos(angle) * distance), 0, (int) (Math.sin(angle) * distance)));
		return Math.abs(pos.getY() - centre.getY()) < 8 ? pos : null;
	}
}
