package pl.realisticseasons.client.particle;

import net.minecraft.client.particle.BillboardParticle;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import pl.realisticseasons.client.ClientSeasonData;
import pl.realisticseasons.client.SeasonColors;
import pl.realisticseasons.network.SeasonSyncPayload;

/** A leaf that sways, spins and is carried by the wind. */
public class FallingLeafParticle extends BillboardParticle {
	private final float phase;
	private final float spin;
	private int restTicks;

	public FallingLeafParticle(ClientWorld world, double x, double y, double z, double vx, double vy, double vz,
			Sprite sprite) {
		super(world, x, y, z, sprite);
		velocityX = vx;
		velocityY = vy;
		velocityZ = vz;
		gravityStrength = 0.06f;
		velocityMultiplier = 0.98f;
		maxAge = 240 + random.nextInt(120);
		scale = 0.09f + random.nextFloat() * 0.05f;
		phase = random.nextFloat() * 6.28f;
		spin = (random.nextFloat() - 0.5f) * 0.25f;
		int colour = SeasonColors.foliage(0x5C9E31, BlockPos.ofFloored(x, y, z));
		float shade = 0.85f + random.nextFloat() * 0.3f;
		setColor(Math.min(1, ((colour >> 16) & 255) / 255f * shade), Math.min(1, ((colour >> 8) & 255) / 255f * shade),
				Math.min(1, (colour & 255) / 255f * shade));
	}

	@Override
	public void tick() {
		super.tick();
		lastZRotation = zRotation;
		if (onGround) {
			if (++restTicks > 80) {
				markDead();
			}
			return;
		}
		SeasonSyncPayload season = ClientSeasonData.season();
		if (season != null) {
			velocityX += Math.cos(season.windAngle()) * season.wind() * 0.004;
			velocityZ += Math.sin(season.windAngle()) * season.wind() * 0.004;
		}
		velocityX += Math.sin(age * 0.12 + phase) * 0.0022;
		velocityZ += Math.cos(age * 0.1 + phase) * 0.0022;
		// Leaves reach a low terminal speed.
		velocityY = Math.max(velocityY, -0.045);
		zRotation += spin;
	}

	@Override
	public BillboardParticle.RenderType getRenderType() {
		return BillboardParticle.RenderType.PARTICLE_ATLAS_TRANSLUCENT;
	}
}
