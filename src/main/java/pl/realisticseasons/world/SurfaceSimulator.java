package pl.realisticseasons.world;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.block.SnowBlock;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.LightType;
import pl.realisticseasons.ClimateContext;
import pl.realisticseasons.block.FallenLeavesBlock;
import pl.realisticseasons.block.LeafShade;
import pl.realisticseasons.block.SeasonalFlowerBlock;
import pl.realisticseasons.core.ClimateType;
import pl.realisticseasons.core.GroundModel;
import pl.realisticseasons.core.Noise;
import pl.realisticseasons.core.Season;
import pl.realisticseasons.core.SeasonCalendar;
import pl.realisticseasons.core.SeasonConfig;
import pl.realisticseasons.core.TemperatureModel;
import pl.realisticseasons.core.Weather;
import pl.realisticseasons.registry.ModBlocks;

/**
 * Applies weather to the terrain by visiting random columns around players. The
 * cost per tick is fixed by the configuration, never by the size of the world.
 */
public final class SurfaceSimulator {
	/** Send to clients without triggering block updates cascades. */
	private static final int FLAGS = Block.NOTIFY_LISTENERS;

	private SurfaceSimulator() {
	}

	static void tick(ServerWorld world, SeasonState state, SeasonCalendar.SeasonDate date, SeasonConfig config) {
		Random random = world.getRandom();
		int radius = config.simulationRadiusChunks * 16;
		for (ServerPlayerEntity player : world.getPlayers(p -> !p.isSpectator())) {
			BlockPos center = player.getBlockPos();
			for (int i = 0; i < config.surfaceSamplesPerTick; i++) {
				int x = center.getX() + random.nextInt(radius * 2 + 1) - radius;
				int z = center.getZ() + random.nextInt(radius * 2 + 1) - radius;
				if (neighbourhoodLoaded(world, x, z)) {
					column(world, state, date, config, x, z, random);
				}
			}
		}
	}

	/** Looking a few blocks around a column must never force a chunk to load. */
	private static boolean neighbourhoodLoaded(ServerWorld world, int x, int z) {
		return world.isChunkLoaded((x - 3) >> 4, (z - 3) >> 4) && world.isChunkLoaded((x - 3) >> 4, (z + 3) >> 4)
				&& world.isChunkLoaded((x + 3) >> 4, (z - 3) >> 4) && world.isChunkLoaded((x + 3) >> 4, (z + 3) >> 4);
	}

	private static void column(ServerWorld world, SeasonState state, SeasonCalendar.SeasonDate date,
			SeasonConfig config, int x, int z, Random random) {
		BlockPos pos = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING, new BlockPos(x, 0, z));
		if (isCover(world.getBlockState(pos.down()))) {
			pos = pos.down();
		}
		BlockPos groundPos = pos.down();
		BlockState cover = world.getBlockState(pos);
		BlockState ground = world.getBlockState(groundPos);

		ClimateType climate = ClimateContext.climateOf(world.getBiome(pos));
		float temperature = TemperatureModel.ambient(climate, date.season(), date.progress(), world.getTimeOfDay(),
				pos.getY(), state.weather, SeasonManager.day());
		Weather local = state.weather.localise(date.season(), temperature, climate);

		if (config.waterFreezing && water(world, groundPos, ground, cover, temperature, climate, random)) {
			return;
		}
		if (config.snowAccumulation) {
			snow(world, state, config, pos, cover, temperature, local, climate);
			cover = world.getBlockState(pos);
		}
		if (config.iceGlaze) {
			glaze(world, pos, groundPos, cover, temperature, local, random);
			cover = world.getBlockState(pos);
		}
		if (config.puddles) {
			puddle(world, state, date, pos, groundPos, cover, temperature, local, climate, random);
			cover = world.getBlockState(pos);
		}
		if (config.fallenLeaves) {
			leaves(world, state, date, config, pos, cover, random);
			cover = world.getBlockState(pos);
		}
		if (config.soilMoisture) {
			soil(world, state, pos, groundPos, ground, cover, temperature, local, climate, random);
		}
		if (config.seasonalFlowers) {
			flowers(world, date.season(), pos, ground, world.getBlockState(pos), temperature, random);
		}
		if (local == Weather.HAIL && cover.getBlock() instanceof CropBlock crop && random.nextInt(4) == 0) {
			shrink(world, pos, crop, cover);
		}
	}

	private static boolean isCover(BlockState state) {
		return state.isOf(Blocks.SNOW) || state.isOf(ModBlocks.FALLEN_LEAVES) || state.isOf(ModBlocks.ICE_GLAZE)
				|| state.isOf(ModBlocks.PUDDLE);
	}

	/** Lakes and rivers freeze from the edges inwards and thaw again. */
	private static boolean water(ServerWorld world, BlockPos pos, BlockState ground, BlockState cover,
			float temperature, ClimateType climate, Random random) {
		if (ground.isOf(Blocks.WATER) && ground.getFluidState().isStill() && cover.isAir() && temperature < -1.5f) {
			boolean edge = false;
			for (Direction direction : new Direction[] {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
				edge |= !world.getBlockState(pos.offset(direction)).isOf(Blocks.WATER);
			}
			if (edge || temperature < -9 && random.nextInt(4) == 0) {
				world.setBlockState(pos, Blocks.ICE.getDefaultState(), Block.NOTIFY_ALL);
				return true;
			}
		}
		// Only floating ice thaws, so ice used in buildings stays. Frozen biomes keep their ice.
		if (ground.isOf(Blocks.ICE) && climate != ClimateType.SNOWY && temperature > 2
				&& world.getBlockState(pos.down()).isOf(Blocks.WATER) && random.nextInt(3) == 0) {
			world.setBlockState(pos, Blocks.WATER.getDefaultState(), Block.NOTIFY_ALL);
			return true;
		}
		return false;
	}

	private static void snow(ServerWorld world, SeasonState state, SeasonConfig config, BlockPos pos,
			BlockState cover, float temperature, Weather local, ClimateType climate) {
		boolean isSnow = cover.isOf(Blocks.SNOW);
		if (!isSnow && !cover.isAir() && !cover.isOf(ModBlocks.FALLEN_LEAVES) && !cover.isOf(ModBlocks.PUDDLE)) {
			return;
		}
		int current = isSnow ? cover.get(SnowBlock.LAYERS) : 0;
		float drift = 0;
		if (state.wind > 0.4f) {
			// Snow piles up in the lee of anything that blocks the wind.
			Direction upwind = Direction.fromHorizontalDegrees(Math.toDegrees(Math.atan2(
					Math.cos(state.windAngle), -Math.sin(state.windAngle))));
			if (world.getBlockState(pos.offset(upwind)).isOpaqueFullCube()) {
				drift = 2.5f * state.wind;
			}
		}
		float noise = Noise.smooth(pos.getX() - state.driftX, pos.getZ() - state.driftZ, 7);
		int target = GroundModel.targetLayers(state.snowDepth[climate.ordinal()], noise, drift, config.maxSnowLayers);
		if (climate == ClimateType.SNOWY) {
			target = Math.max(target, Math.min(current, 1));
		}
		boolean snowing = local == Weather.SNOW || local == Weather.BLIZZARD;
		// Falling snow settles even when the air is slightly above freezing.
		if (target > current && temperature <= (snowing ? 5 : 1)) {
			BlockState snow = Blocks.SNOW.getDefaultState().with(SnowBlock.LAYERS, current + 1);
			if (world.getLightLevel(LightType.BLOCK, pos) < 10 && snow.canPlaceAt(world, pos)) {
				world.setBlockState(pos, snow, FLAGS);
			}
		} else if (target < current && (temperature > 0 || local == Weather.BLIZZARD)) {
			world.setBlockState(pos, current > 1 ? cover.with(SnowBlock.LAYERS, current - 1)
					: Blocks.AIR.getDefaultState(), FLAGS);
		}
	}

	private static void glaze(ServerWorld world, BlockPos pos, BlockPos groundPos, BlockState cover,
			float temperature, Weather local, Random random) {
		if (local == Weather.FREEZING_RAIN && temperature < 8 && cover.isAir() && world.isSkyVisible(pos)
				&& world.getBlockState(groundPos).isSideSolidFullSquare(world, groundPos, Direction.UP)
				&& random.nextInt(3) == 0) {
			world.setBlockState(pos, ModBlocks.ICE_GLAZE.getDefaultState(), FLAGS);
		} else if (cover.isOf(ModBlocks.ICE_GLAZE) && local != Weather.FREEZING_RAIN && temperature > 1) {
			world.removeBlock(pos, false);
		}
	}

	private static void puddle(ServerWorld world, SeasonState state, SeasonCalendar.SeasonDate date, BlockPos pos,
			BlockPos groundPos, BlockState cover, float temperature, Weather local, ClimateType climate, Random random) {
		if (cover.isOf(ModBlocks.PUDDLE)) {
			if (temperature < -0.5f) {
				world.setBlockState(pos, ModBlocks.ICE_GLAZE.getDefaultState(), FLAGS);
			} else if (!local.precipitates() && random.nextInt(4) == 0) {
				world.removeBlock(pos, false);
			}
			return;
		}
		boolean downpour = local == Weather.DOWNPOUR || local == Weather.THUNDERSTORM
				|| local == Weather.RAIN && date.season() == Season.SPRING;
		if (downpour && temperature > 0 && cover.isAir() && state.soilMoisture[climate.ordinal()] > 0.75f
				&& random.nextInt(10) == 0 && world.isSkyVisible(pos) && isFlat(world, groundPos)) {
			world.setBlockState(pos, ModBlocks.PUDDLE.getDefaultState(), FLAGS);
		}
	}

	private static boolean isFlat(ServerWorld world, BlockPos ground) {
		for (Direction direction : new Direction[] {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
			BlockPos side = ground.offset(direction);
			if (!world.getBlockState(side).isSideSolidFullSquare(world, side, Direction.UP)) {
				return false;
			}
		}
		return world.getBlockState(ground).isSideSolidFullSquare(world, ground, Direction.UP);
	}

	private static void leaves(ServerWorld world, SeasonState state, SeasonCalendar.SeasonDate date,
			SeasonConfig config, BlockPos pos, BlockState cover, Random random) {
		if (cover.isOf(ModBlocks.FALLEN_LEAVES)) {
			if ((date.season() == Season.SPRING || date.season() == Season.SUMMER) && random.nextInt(6) == 0) {
				int layers = cover.get(FallenLeavesBlock.LAYERS);
				world.setBlockState(pos, layers > 1 ? cover.with(FallenLeavesBlock.LAYERS, layers - 1)
						: Blocks.AIR.getDefaultState(), FLAGS);
			} else if (state.wind > 0.55f && random.nextFloat() < state.wind * 0.5f) {
				blow(world, state, pos, cover);
			}
			return;
		}
		if (date.season() != Season.AUTUMN || date.progress() < 0.2f
				|| random.nextFloat() > 0.5f * config.leafFallAmount) {
			return;
		}
		// Is there a canopy above the ground of this column?
		BlockPos floor = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, pos);
		if (isCover(world.getBlockState(floor.down()))) {
			floor = floor.down();
		}
		BlockPos canopy = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING, pos).down();
		if (canopy.getY() <= floor.getY() || !world.getBlockState(canopy).isIn(BlockTags.LEAVES)) {
			return;
		}
		BlockState existing = world.getBlockState(floor);
		if (existing.isOf(ModBlocks.FALLEN_LEAVES)) {
			if (existing.get(FallenLeavesBlock.LAYERS) < 4 && random.nextInt(3) == 0) {
				world.setBlockState(floor, existing.with(FallenLeavesBlock.LAYERS,
						existing.get(FallenLeavesBlock.LAYERS) + 1), FLAGS);
			}
			return;
		}
		float tree = Noise.hash(canopy.getX() >> 3, 0, canopy.getZ() >> 3);
		LeafShade shade = date.progress() > 0.8f ? LeafShade.BROWN : LeafShade.values()[(int) (tree * 997) % 3];
		BlockState litter = ModBlocks.FALLEN_LEAVES.getDefaultState().with(FallenLeavesBlock.SHADE, shade);
		if (existing.isAir() && litter.canPlaceAt(world, floor)) {
			world.setBlockState(floor, litter, FLAGS);
		}
	}

	private static void blow(ServerWorld world, SeasonState state, BlockPos pos, BlockState cover) {
		int dx = (int) Math.round(Math.cos(state.windAngle));
		int dz = (int) Math.round(Math.sin(state.windAngle));
		BlockPos target = pos.add(dx, 0, dz);
		if (!world.isChunkLoaded(target.getX() >> 4, target.getZ() >> 4)) {
			return;
		}
		BlockState there = world.getBlockState(target);
		int layers = cover.get(FallenLeavesBlock.LAYERS);
		BlockState moved = null;
		if (there.isAir() && cover.with(FallenLeavesBlock.LAYERS, 1).canPlaceAt(world, target)) {
			moved = cover.with(FallenLeavesBlock.LAYERS, 1);
		} else if (there.isOf(ModBlocks.FALLEN_LEAVES) && there.get(FallenLeavesBlock.LAYERS) < 4) {
			moved = there.with(FallenLeavesBlock.LAYERS, there.get(FallenLeavesBlock.LAYERS) + 1);
		}
		if (moved != null) {
			world.setBlockState(target, moved, FLAGS);
			world.setBlockState(pos, layers > 1 ? cover.with(FallenLeavesBlock.LAYERS, layers - 1)
					: Blocks.AIR.getDefaultState(), FLAGS);
		}
	}

	private static void soil(ServerWorld world, SeasonState state, BlockPos pos, BlockPos groundPos,
			BlockState ground, BlockState cover, float temperature, Weather local, ClimateType climate, Random random) {
		if (!ground.isOf(Blocks.FARMLAND)) {
			return;
		}
		int moisture = ground.get(FarmlandBlock.MOISTURE);
		if (local.precipitates() && temperature > 0 && world.isSkyVisible(pos)) {
			if (moisture < 7) {
				world.setBlockState(groundPos, ground.with(FarmlandBlock.MOISTURE, 7), FLAGS);
			}
		} else if (state.soilMoisture[climate.ordinal()] < 0.2f && temperature > 28) {
			if (moisture > 0 && moisture < 7) {
				world.setBlockState(groundPos, ground.with(FarmlandBlock.MOISTURE, moisture - 1), FLAGS);
			} else if (moisture == 0 && cover.getBlock() instanceof CropBlock crop && random.nextInt(8) == 0) {
				shrink(world, pos, crop, cover);
			}
		}
	}

	/** Withers a crop by one growth stage. */
	private static void shrink(ServerWorld world, BlockPos pos, CropBlock crop, BlockState state) {
		int age = crop.getAge(state);
		if (age > 0) {
			world.setBlockState(pos, crop.withAge(age - 1), FLAGS);
		}
	}

	private static void flowers(ServerWorld world, Season season, BlockPos pos, BlockState ground, BlockState cover,
			float temperature, Random random) {
		if (cover.getBlock() instanceof SeasonalFlowerBlock flower) {
			if ((!flower.bloomsIn(season) || temperature < -2) && random.nextInt(3) == 0) {
				world.removeBlock(pos, false);
			}
			return;
		}
		if (!cover.isAir() || !ground.isOf(Blocks.GRASS_BLOCK) || temperature < 3 || random.nextInt(250) != 0) {
			return;
		}
		// Keep meadows sparse.
		for (BlockPos near : BlockPos.iterate(pos.add(-3, -1, -3), pos.add(3, 1, 3))) {
			if (world.getBlockState(near).getBlock() instanceof SeasonalFlowerBlock) {
				return;
			}
		}
		var candidates = ModBlocks.FLOWERS.stream().filter(f -> f.bloomsIn(season)).toList();
		if (!candidates.isEmpty()) {
			world.setBlockState(pos, candidates.get(random.nextInt(candidates.size())).getDefaultState(), FLAGS);
		}
	}
}
