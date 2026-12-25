package pl.realisticseasons.world;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.block.Block;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import pl.realisticseasons.ClimateContext;
import pl.realisticseasons.config.ConfigManager;
import pl.realisticseasons.core.ClimateType;
import pl.realisticseasons.core.GrowthModel;
import pl.realisticseasons.core.TemperatureModel;

/** Decides whether a vanilla growth tick may happen. */
public final class PlantGrowth {
	private static final TagKey<Block> GLASS = TagKey.of(RegistryKeys.BLOCK, Identifier.of("c", "glass_blocks"));

	private PlantGrowth() {
	}

	public static boolean allows(ServerWorld world, BlockPos pos, BlockState state, GrowthModel.Plant plant, Random random) {
		ClimateContext.Snapshot snapshot = ClimateContext.get();
		SeasonState saved = SeasonManager.state();
		if (snapshot == null || saved == null || !ConfigManager.get().cropSeasons
				|| world.getRegistryKey() != World.OVERWORLD) {
			return true;
		}
		ClimateType climate = ClimateContext.climateOf(world.getBiome(pos));
		float temperature = TemperatureModel.ambient(climate, snapshot.season(), snapshot.progress(),
				// growth depends on the daily mean, not on the hour of the random tick
				2000, pos.getY(), snapshot.weather(), snapshot.day());
		BlockState below = world.getBlockState(pos.down());
		boolean irrigated = below.isOf(Blocks.FARMLAND) && below.get(FarmlandBlock.MOISTURE) >= 5;
		float chance = GrowthModel.chance(plant, snapshot.season(), temperature,
				saved.soilMoisture[climate.ordinal()], irrigated, underGlass(world, pos));
		return random.nextFloat() < chance;
	}

	private static boolean underGlass(ServerWorld world, BlockPos pos) {
		for (int y = 1; y <= 12; y++) {
			if (world.getBlockState(pos.up(y)).isIn(GLASS)) {
				return true;
			}
		}
		return false;
	}
}
