package pl.realisticseasons.client.effect;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.random.Random;
import pl.realisticseasons.client.ClientConfig;
import pl.realisticseasons.client.ClientSeasonData;
import pl.realisticseasons.core.Season;
import pl.realisticseasons.core.Weather;
import pl.realisticseasons.network.PlayerClimatePayload;
import pl.realisticseasons.network.SeasonSyncPayload;
import pl.realisticseasons.registry.ModSounds;

public final class AmbientSounds {
	private static Loop wind;
	private static Loop blizzard;
	private static int ticks;

	private AmbientSounds() {
	}

	/** A looping sound whose volume glides towards a target and stops at zero. */
	private static final class Loop extends MovingSoundInstance {
		private float target;

		Loop(SoundEvent sound) {
			super(sound, SoundCategory.AMBIENT, Random.create());
			repeat = true;
			repeatDelay = 0;
			relative = true;
			attenuationType = SoundInstance.AttenuationType.NONE;
			volume = 0.01f;
		}

		@Override
		public void tick() {
			volume += Math.max(-0.01f, Math.min(0.01f, target - volume));
			if (target <= 0 && volume <= 0.011f) {
				setDone();
			}
		}
	}

	public static void reset() {
		wind = null;
		blizzard = null;
	}

	private static Loop drive(MinecraftClient client, Loop loop, SoundEvent sound, float target) {
		if (loop != null && loop.isDone()) {
			loop = null;
		}
		if (loop == null) {
			if (target <= 0.02f) {
				return null;
			}
			loop = new Loop(sound);
			client.getSoundManager().play(loop);
		}
		loop.target = target;
		return loop;
	}

	public static void tick(MinecraftClient client) {
		ticks++;
		ClientConfig config = ClientConfig.get();
		SeasonSyncPayload sync = ClientSeasonData.season();
		PlayerClimatePayload climate = ClientSeasonData.climate();
		Season season = ClientSeasonData.currentSeason();
		if (sync == null || climate == null || season == null) {
			return;
		}
		boolean outdoors = client.world.isSkyVisible(client.player.getBlockPos().up());
		float exposure = config.ambientSounds ? config.ambientVolume * (outdoors ? 1 : 0.2f) : 0;
		Weather weather = ClientSeasonData.localWeather();
		boolean storm = weather == Weather.BLIZZARD;
		wind = drive(client, wind, ModSounds.WIND, storm ? 0 : Math.max(0, sync.wind() - 0.15f) * exposure);
		blizzard = drive(client, blizzard, ModSounds.BLIZZARD, storm ? exposure : 0);

		if (exposure <= 0 || !outdoors) {
			return;
		}
		Random random = client.world.getRandom();
		if (weather == Weather.HAIL && ticks % 14 == 0) {
			play(client, ModSounds.HAIL, 0.9f + random.nextFloat() * 0.2f, exposure * 0.6f);
		}
		long time = Math.floorMod(client.world.getTimeOfDay(), 24000L);
		if (ticks % 100 != 0 || weather.precipitates() || climate.ambient() < 5) {
			return;
		}
		boolean day = time < 10000;
		if ((season == Season.SPRING || season == Season.SUMMER) && day && random.nextInt(3) == 0) {
			play(client, ModSounds.BIRDS, 0.9f + random.nextFloat() * 0.2f, exposure * 0.35f);
		} else if ((season == Season.SUMMER || season == Season.AUTUMN) && time > 13000 && time < 22000
				&& climate.ambient() > 10 && random.nextInt(2) == 0) {
			play(client, ModSounds.CRICKETS, 0.95f + random.nextFloat() * 0.1f, exposure * 0.25f);
		}
	}

	private static void play(MinecraftClient client, SoundEvent sound, float pitch, float volume) {
		client.getSoundManager().play(PositionedSoundInstance.ambient(sound, pitch, volume));
	}
}
