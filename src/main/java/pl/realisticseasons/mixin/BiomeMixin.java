package pl.realisticseasons.mixin;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.realisticseasons.ClimateContext;

/** Rain becomes snow in cold seasons, and snowy biomes get rain in warm ones. */
@Mixin(Biome.class)
public abstract class BiomeMixin {
	@Inject(method = "getPrecipitation", at = @At("RETURN"), cancellable = true)
	private void realisticseasons$seasonalPrecipitation(BlockPos pos, int seaLevel,
			CallbackInfoReturnable<Biome.Precipitation> cir) {
		ClimateContext.Snapshot snapshot = ClimateContext.get();
		if (snapshot == null || cir.getReturnValue() == Biome.Precipitation.NONE) {
			return;
		}
		float temperature = ClimateContext.biomeTemperature((Biome) (Object) this, snapshot);
		cir.setReturnValue(temperature <= 0.5f ? Biome.Precipitation.SNOW : Biome.Precipitation.RAIN);
	}
}
