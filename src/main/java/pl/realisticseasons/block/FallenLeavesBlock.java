package pl.realisticseasons.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

/** Leaf litter in one to four layers that slowly turns brown and rots away. */
public class FallenLeavesBlock extends GroundCoverBlock {
	public static final MapCodec<FallenLeavesBlock> CODEC = createCodec(FallenLeavesBlock::new);
	public static final IntProperty LAYERS = IntProperty.of("layers", 1, 4);
	public static final EnumProperty<LeafShade> SHADE = EnumProperty.of("shade", LeafShade.class);

	public FallenLeavesBlock(Settings settings) {
		super(settings);
		setDefaultState(getDefaultState().with(LAYERS, 1).with(SHADE, LeafShade.ORANGE));
	}

	@Override
	protected MapCodec<FallenLeavesBlock> getCodec() {
		return CODEC;
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		builder.add(LAYERS, SHADE);
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return Block.createCuboidShape(0, 0, 0, 16, state.get(LAYERS), 16);
	}

	@Override
	protected void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
		// Rain speeds up decomposition.
		if (random.nextInt(world.hasRain(pos.up()) ? 3 : 8) != 0) {
			return;
		}
		if (state.get(SHADE) != LeafShade.BROWN) {
			world.setBlockState(pos, state.with(SHADE, LeafShade.BROWN), Block.NOTIFY_LISTENERS);
		} else if (state.get(LAYERS) > 1) {
			world.setBlockState(pos, state.with(LAYERS, state.get(LAYERS) - 1), Block.NOTIFY_LISTENERS);
		} else {
			world.removeBlock(pos, false);
		}
	}
}
