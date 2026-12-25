package pl.realisticseasons.registry;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import pl.realisticseasons.RealisticSeasons;

public final class ModSounds {
	public static final SoundEvent WIND = create("ambient.wind");
	public static final SoundEvent BLIZZARD = create("ambient.blizzard");
	public static final SoundEvent BIRDS = create("ambient.birds");
	public static final SoundEvent CRICKETS = create("ambient.crickets");
	public static final SoundEvent HAIL = create("weather.hail");
	public static final SoundEvent SNOW_CRUNCH = create("step.snow_crunch");
	public static final SoundEvent LEAVES_RUSTLE = create("step.leaves_rustle");

	private ModSounds() {
	}

	private static SoundEvent create(String name) {
		Identifier id = RealisticSeasons.id(name);
		return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
	}

	public static void register() {
		// Loading this class performs the registration.
	}
}
