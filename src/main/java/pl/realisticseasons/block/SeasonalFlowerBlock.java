package pl.realisticseasons.block;

import com.mojang.serialization.MapCodec;
import java.util.EnumSet;
import net.minecraft.block.BlockState;
import net.minecraft.block.PlantBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import pl.realisticseasons.core.Season;

/** A wild flower that only appears and survives in its own season. */
public class SeasonalFlowerBlock extends PlantBlock {
	private final EnumSet<Season> seasons;

	public SeasonalFlowerBlock(EnumSet<Season> seasons, Settings settings) {
		super(settings);
		this.seasons = seasons;
	}

	public boolean bloomsIn(Season season) {
		return seasons.contains(season);
	}

	@Override
	protected MapCodec<SeasonalFlowerBlock> getCodec() {
		return createCodec(settings -> new SeasonalFlowerBlock(seasons, settings));
	}

	@Override
	protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		Vec3d offset = state.getModelOffset(pos);
		return createCuboidShape(5, 0, 5, 11, 10, 11).offset(offset.x, offset.y, offset.z);
	}
}
