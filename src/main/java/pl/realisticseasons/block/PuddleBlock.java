package pl.realisticseasons.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;

/** Shallow standing water left by downpours. It never flows or damages builds. */
public class PuddleBlock extends GroundCoverBlock {
	public static final MapCodec<PuddleBlock> CODEC = createCodec(PuddleBlock::new);

	public PuddleBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected MapCodec<PuddleBlock> getCodec() {
		return CODEC;
	}

	@Override
	protected void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
		if (!world.hasRain(pos) && random.nextInt(3) == 0) {
			world.removeBlock(pos, false);
		}
	}
}
