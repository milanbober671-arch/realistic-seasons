package pl.realisticseasons.mixin;

import net.minecraft.entity.passive.AnimalEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.realisticseasons.ClimateContext;
import pl.realisticseasons.config.ConfigManager;
import pl.realisticseasons.core.Season;

/** Animals do not breed in winter. */
@Mixin(AnimalEntity.class)
public abstract class AnimalEntityMixin {
	@Inject(method = "canEat", at = @At("HEAD"), cancellable = true)
	private void realisticseasons$noWinterBreeding(CallbackInfoReturnable<Boolean> cir) {
		ClimateContext.Snapshot snapshot = ClimateContext.get();
		if (snapshot != null && snapshot.season() == Season.WINTER && ConfigManager.get().animalBehaviour) {
			cir.setReturnValue(false);
		}
	}
}
