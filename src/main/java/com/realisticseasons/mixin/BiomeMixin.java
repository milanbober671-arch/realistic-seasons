package com.realisticseasons.mixin;

import com.realisticseasons.Season;
import com.realisticseasons.SeasonState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** In winter, temperate biomes get snow instead of rain. */
@Mixin(Biome.class)
public abstract class BiomeMixin {
    @Inject(method = "getPrecipitationAt", at = @At("RETURN"), cancellable = true)
    private void rs$winterSnow(BlockPos pos, int seaLevel, CallbackInfoReturnable<Biome.Precipitation> cir) {
        if (SeasonState.season() == Season.WINTER
                && cir.getReturnValue() == Biome.Precipitation.RAIN
                && ((Biome) (Object) this).getBaseTemperature() <= 0.85F) {
            cir.setReturnValue(Biome.Precipitation.SNOW);
        }
    }
}
