package com.realisticseasons.mixin.client;

import com.realisticseasons.client.Atmosphere;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeProbe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Fog and sky are read by the camera through this probe. */
@Mixin(EnvironmentAttributeProbe.class)
public abstract class EnvironmentProbeMixin {
    @SuppressWarnings("unchecked")
    @Inject(method = "getValue", at = @At("RETURN"), cancellable = true)
    private <V> void rs$season(EnvironmentAttribute<V> attribute, float partialTick, CallbackInfoReturnable<V> cir) {
        Object original = cir.getReturnValue();
        Object changed = Atmosphere.apply(attribute, original);
        if (changed != original) cir.setReturnValue((V) changed);
    }
}
