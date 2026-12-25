package pl.realisticseasons.client.particle;

import net.minecraft.client.particle.BillboardParticle;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.world.ClientWorld;

/** Wind blown snow, hail stones and rising heat shimmer. */
public class WeatherParticle extends BillboardParticle {
	public enum Kind {
		SNOW, HAIL, HAZE
	}

	private final Kind kind;

	public WeatherParticle(ClientWorld world, double x, double y, double z, double vx, double vy, double vz,
			Sprite sprite, Kind kind) {
		super(world, x, y, z, sprite);
		this.kind = kind;
		velocityX = vx;
		velocityY = vy;
		velocityZ = vz;
		velocityMultiplier = 1.0f;
		switch (kind) {
			case SNOW -> {
				maxAge = 30 + random.nextInt(20);
				scale = 0.05f + random.nextFloat() * 0.05f;
				gravityStrength = 0.02f;
			}
			case HAIL -> {
				maxAge = 40;
				scale = 0.07f;
				gravityStrength = 1.2f;
			}
			case HAZE -> {
				maxAge = 40 + random.nextInt(30);
				scale = 0.5f + random.nextFloat() * 0.5f;
				gravityStrength = 0;
				collidesWithWorld = false;
				setAlpha(0);
			}
		}
	}

	@Override
	public void tick() {
		super.tick();
		if (kind == Kind.HAZE) {
			setAlpha((float) Math.sin(Math.PI * age / maxAge) * 0.09f);
			velocityX = Math.sin(age * 0.35) * 0.006;
		} else if (onGround) {
			markDead();
		}
	}

	@Override
	public BillboardParticle.RenderType getRenderType() {
		return BillboardParticle.RenderType.PARTICLE_ATLAS_TRANSLUCENT;
	}
}
