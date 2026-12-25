package pl.realisticseasons.client.mixin;

import net.minecraft.client.color.world.BiomeColors;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockRenderView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.realisticseasons.client.SeasonColors;

/** Seasonal tint for grass, leaves and vines. */
@Mixin(BiomeColors.class)
public abstract class BiomeColorsMixin {
	@Inject(method = "getGrassColor", at = @At("RETURN"), cancellable = true)
	private static void realisticseasons$grass(BlockRenderView world, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
		cir.setReturnValue(SeasonColors.grass(cir.getReturnValue(), pos));
	}

	@Inject(method = "getFoliageColor", at = @At("RETURN"), cancellable = true)
	private static void realisticseasons$foliage(BlockRenderView world, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
		cir.setReturnValue(SeasonColors.foliage(cir.getReturnValue(), pos));
	}
}
