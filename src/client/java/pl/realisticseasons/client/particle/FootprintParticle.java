package pl.realisticseasons.client.particle;

import net.minecraft.block.Blocks;
import net.minecraft.client.particle.BillboardParticle;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import pl.realisticseasons.client.ClientSeasonData;
import pl.realisticseasons.core.Weather;

/** A boot print lying flat on the snow; fresh snowfall covers it quickly. */
public class FootprintParticle extends BillboardParticle {
	private final float yaw;

	public FootprintParticle(ClientWorld world, double x, double y, double z, float yaw, Sprite sprite) {
		super(world, x, y, z, sprite);
		this.yaw = yaw;
		maxAge = 1200;
		scale = 0.16f;
		gravityStrength = 0;
		collidesWithWorld = false;
		setAlpha(0.65f);
	}

	@Override
	public BillboardParticle.Rotator getRotator() {
		// Face up, with the toe pointing along the walking direction.
		return (rotation, camera, tickProgress) -> rotation.rotationY(yaw + (float) Math.PI).rotateX((float) (-Math.PI / 2));
	}

	@Override
	public void tick() {
		lastX = x;
		lastY = y;
		lastZ = z;
		Weather weather = ClientSeasonData.localWeather();
		age += weather == Weather.SNOW ? 4 : weather == Weather.BLIZZARD ? 10 : weather.precipitates() ? 3 : 1;
		BlockPos below = BlockPos.ofFloored(x, y - 0.06, z);
		boolean snowGone = age % 20 == 0 && !world.getBlockState(below).isOf(Blocks.SNOW)
				&& !world.getBlockState(below).isOf(Blocks.SNOW_BLOCK);
		if (age >= maxAge || snowGone) {
			markDead();
			return;
		}
		setAlpha(0.65f * Math.min(1, (maxAge - age) / 400f));
	}

	@Override
	public BillboardParticle.RenderType getRenderType() {
		return BillboardParticle.RenderType.PARTICLE_ATLAS_TRANSLUCENT;
	}
}
