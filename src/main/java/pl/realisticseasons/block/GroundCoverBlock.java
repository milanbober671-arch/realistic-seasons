package pl.realisticseasons.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldView;
import net.minecraft.world.tick.ScheduledTickView;

/** A thin layer that lies on a solid surface and breaks when the support goes away. */
public abstract class GroundCoverBlock extends Block {
	protected GroundCoverBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected abstract MapCodec<? extends Block> getCodec();

	@Override
	protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return Block.createCuboidShape(0, 0, 0, 16, 1, 16);
	}

	@Override
	protected boolean canPlaceAt(BlockState state, WorldView world, BlockPos pos) {
		BlockState below = world.getBlockState(pos.down());
		return below.isSideSolidFullSquare(world, pos.down(), Direction.UP) || below.isIn(net.minecraft.registry.tag.BlockTags.LEAVES);
	}

	@Override
	protected BlockState getStateForNeighborUpdate(BlockState state, WorldView world, ScheduledTickView tickView,
			BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, Random random) {
		return canPlaceAt(state, world, pos) ? state : Blocks.AIR.getDefaultState();
	}
}
