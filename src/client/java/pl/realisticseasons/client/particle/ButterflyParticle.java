package pl.realisticseasons.client.particle;

import net.minecraft.client.particle.BillboardParticle;
import net.minecraft.client.particle.SpriteProvider;
import net.minecraft.client.world.ClientWorld;

/** Fluttering insect with a two frame wing beat. */
public class ButterflyParticle extends BillboardParticle {
	private static final float[][] COLOURS = {{1.0f, 0.75f, 0.2f}, {0.95f, 0.95f, 0.95f}, {0.45f, 0.65f, 1.0f}};

	private final SpriteProvider sprites;
	private final double homeY;

	public ButterflyParticle(ClientWorld world, double x, double y, double z, SpriteProvider sprites, int colour) {
		super(world, x, y, z, sprites.getFirst());
		this.sprites = sprites;
		this.homeY = y;
		maxAge = 200 + random.nextInt(200);
		scale = 0.1f;
		gravityStrength = 0;
		velocityMultiplier = 0.9f;
		setColor(COLOURS[colour][0], COLOURS[colour][1], COLOURS[colour][2]);
	}

	@Override
	public void tick() {
		super.tick();
		velocityX += (random.nextDouble() - 0.5) * 0.03;
		velocityZ += (random.nextDouble() - 0.5) * 0.03;
		velocityY += (random.nextDouble() - 0.5) * 0.02 + (homeY - y) * 0.003;
		setSprite(sprites.getSprite(age / 3 % 2, 1));
	}

	@Override
	public BillboardParticle.RenderType getRenderType() {
		return BillboardParticle.RenderType.PARTICLE_ATLAS_TRANSLUCENT;
	}
}
