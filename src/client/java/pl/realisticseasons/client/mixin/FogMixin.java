package pl.realisticseasons.client.mixin;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.fog.AtmosphericFogModifier;
import net.minecraft.client.render.fog.FogData;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.realisticseasons.client.ClientSeasonData;
import pl.realisticseasons.client.effect.AmbientEffects;
import pl.realisticseasons.core.ColorModel;
import pl.realisticseasons.core.Season;

/** Weather visibility and a subtle seasonal tint of the air. Cosmetic, so never fatal. */
@Mixin(AtmosphericFogModifier.class)
public abstract class FogMixin {
	@Inject(method = "applyStartEndModifier", at = @At("TAIL"), require = 0)
	private void realisticseasons$weatherFog(FogData data, Camera camera, ClientWorld world, float viewDistance,
			RenderTickCounter tickCounter, CallbackInfo ci) {
		float strength = AmbientEffects.fogStrength();
		if (strength <= 0) {
			return;
		}
		float end = AmbientEffects.fogDistance();
		data.environmentalStart += (end * 0.1f - data.environmentalStart) * strength;
		data.environmentalEnd += (Math.min(end, data.environmentalEnd) - data.environmentalEnd) * strength;
		data.skyEnd += (Math.min(end, data.skyEnd) - data.skyEnd) * strength;
		data.cloudEnd += (Math.min(end, data.cloudEnd) - data.cloudEnd) * strength;
	}

	@Inject(method = "getFogColor", at = @At("RETURN"), cancellable = true, require = 0)
	private void realisticseasons$seasonalAir(ClientWorld world, Camera camera, int viewDistance, float skyDarkness,
			CallbackInfoReturnable<Integer> cir) {
		Season season = ClientSeasonData.currentSeason();
		if (season == null || world.getRegistryKey() != net.minecraft.world.World.OVERWORLD) {
			return;
		}
		int original = cir.getReturnValue();
		int rgb = original & 0xFFFFFF;
		// Keep nights dark: scale the tint by the brightness of the original colour.
		float light = Math.max((rgb >> 16) & 255, Math.max((rgb >> 8) & 255, rgb & 255)) / 255f;
		int tint = switch (season) {
			case SPRING -> 0xC4E4FF;
			case SUMMER -> 0xFFE9B0;
			case AUTUMN -> 0xD9B58A;
			case WINTER -> 0xD5E2F2;
		};
		float amount = (season == Season.WINTER || season == Season.AUTUMN ? 0.22f : 0.1f) * light;
		cir.setReturnValue((original & 0xFF000000) | ColorModel.mix(rgb, tint, amount));
	}
}
