package pl.realisticseasons.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.block.StemBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.realisticseasons.core.GrowthModel;
import pl.realisticseasons.world.PlantGrowth;

@Mixin({CropBlock.class, StemBlock.class})
public abstract class CropGrowthMixin {
	@Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
	private void realisticseasons$seasonalGrowth(BlockState state, ServerWorld world, BlockPos pos, Random random,
			CallbackInfo ci) {
		GrowthModel.Plant plant;
		if (state.isOf(Blocks.WHEAT)) {
			plant = GrowthModel.Plant.WHEAT;
		} else if (state.isOf(Blocks.CARROTS)) {
			plant = GrowthModel.Plant.CARROT;
		} else if (state.isOf(Blocks.POTATOES)) {
			plant = GrowthModel.Plant.POTATO;
		} else if (state.isOf(Blocks.BEETROOTS)) {
			plant = GrowthModel.Plant.BEETROOT;
		} else if (state.isOf(Blocks.MELON_STEM) || state.isOf(Blocks.PUMPKIN_STEM)) {
			plant = GrowthModel.Plant.WARM_LOVING;
		} else {
			plant = GrowthModel.Plant.OTHER;
		}
		if (!PlantGrowth.allows(world, pos, state, plant, random)) {
			ci.cancel();
		}
	}
}
