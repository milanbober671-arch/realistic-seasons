package pl.realisticseasons.mixin;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.realisticseasons.ClimateContext;

/** Every biome gets the same kind of precipitation, chosen by season and weather. */
@Mixin(Biome.class)
public abstract class BiomeMixin {
	@Inject(method = "getPrecipitation", at = @At("RETURN"), cancellable = true)
	private void realisticseasons$seasonalPrecipitation(BlockPos pos, int seaLevel,
			CallbackInfoReturnable<Biome.Precipitation> cir) {
		ClimateContext.Snapshot snapshot = ClimateContext.get();
		if (snapshot == null || cir.getReturnValue() == Biome.Precipitation.NONE) {
			return;
		}
		cir.setReturnValue(snapshot.weather().fallsAsSnow(snapshot.season())
				? Biome.Precipitation.SNOW : Biome.Precipitation.RAIN);
	}
}
