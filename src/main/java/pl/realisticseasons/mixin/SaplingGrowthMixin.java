package pl.realisticseasons.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.block.SaplingBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.realisticseasons.core.GrowthModel;
import pl.realisticseasons.world.PlantGrowth;

@Mixin(SaplingBlock.class)
public abstract class SaplingGrowthMixin {
	@Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
	private void realisticseasons$seasonalGrowth(BlockState state, ServerWorld world, BlockPos pos, Random random,
			CallbackInfo ci) {
		if (!PlantGrowth.allows(world, pos, state, GrowthModel.Plant.SAPLING, random)) {
			ci.cancel();
		}
	}
}
