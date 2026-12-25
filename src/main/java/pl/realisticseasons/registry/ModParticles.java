package pl.realisticseasons.registry;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import pl.realisticseasons.RealisticSeasons;

public final class ModParticles {
	public static final SimpleParticleType FALLING_LEAF = create("falling_leaf");
	public static final SimpleParticleType SNOW_GUST = create("snow_gust");
	public static final SimpleParticleType HAIL = create("hail");
	public static final SimpleParticleType BUTTERFLY = create("butterfly");
	public static final SimpleParticleType FOOTPRINT = create("footprint");
	public static final SimpleParticleType HEAT_HAZE = create("heat_haze");

	private ModParticles() {
	}

	private static SimpleParticleType create(String name) {
		return Registry.register(Registries.PARTICLE_TYPE, RealisticSeasons.id(name), FabricParticleTypes.simple());
	}

	public static void register() {
		// Loading this class performs the registration.
	}
}
