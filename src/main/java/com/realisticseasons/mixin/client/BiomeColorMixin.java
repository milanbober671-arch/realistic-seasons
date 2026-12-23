package com.realisticseasons.mixin.client;

import com.realisticseasons.client.SeasonColors;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Biome.class)
public abstract class BiomeColorMixin {
    @Inject(method = "getGrassColor", at = @At("RETURN"), cancellable = true)
    private void rs$grass(double x, double z, CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(SeasonColors.grass(cir.getReturnValueI()));
    }

    @Inject(method = "getFoliageColor", at = @At("RETURN"), cancellable = true)
    private void rs$foliage(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(SeasonColors.foliage(cir.getReturnValueI()));
    }

    @Inject(method = "getDryFoliageColor", at = @At("RETURN"), cancellable = true)
    private void rs$dryFoliage(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(SeasonColors.foliage(cir.getReturnValueI()));
    }

    @Inject(method = "getWaterColor", at = @At("RETURN"), cancellable = true)
    private void rs$water(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(SeasonColors.water(cir.getReturnValueI()));
    }
}
