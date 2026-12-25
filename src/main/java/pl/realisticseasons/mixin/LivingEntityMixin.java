package pl.realisticseasons.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import pl.realisticseasons.player.PlayerClimate;

/** Freezing or overheated players heal more slowly. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@ModifyVariable(method = "heal", at = @At("HEAD"), argsOnly = true)
	private float realisticseasons$slowHealing(float amount) {
		if ((Object) this instanceof ServerPlayerEntity player) {
			return amount * PlayerClimate.stageOf(player).healing;
		}
		return amount;
	}
}
