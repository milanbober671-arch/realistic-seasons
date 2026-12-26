package pl.realisticseasons.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import pl.realisticseasons.ClimateContext;
import pl.realisticseasons.core.Weather;

/** Slippery crust left by freezing rain or frozen puddles. */
public class IceGlazeBlock extends GroundCoverBlock {
	public static final MapCodec<IceGlazeBlock> CODEC = createCodec(IceGlazeBlock::new);

	public IceGlazeBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected MapCodec<IceGlazeBlock> getCodec() {
		return CODEC;
	}

	@Override
	protected void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
		ClimateContext.Snapshot snapshot = ClimateContext.get();
		if (snapshot != null && snapshot.weather() != Weather.FREEZING_RAIN && ClimateContext.biomeTemperature(world.getBiome(pos).value(), snapshot) > 1) {
			world.removeBlock(pos, false);
		}
	}
}
