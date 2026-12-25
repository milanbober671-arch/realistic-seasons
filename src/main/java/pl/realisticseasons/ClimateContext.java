package pl.realisticseasons;

import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.world.biome.Biome;
import pl.realisticseasons.core.ClimateType;
import pl.realisticseasons.core.Season;
import pl.realisticseasons.core.TemperatureModel;
import pl.realisticseasons.core.Weather;

/**
 * Snapshot of the climate, readable from any thread. The server writes it every
 * tick; a remote client writes it from sync packets.
 */
public final class ClimateContext {
	public record Snapshot(Season season, float progress, long day, long timeOfDay, Weather weather) {
	}

	private static volatile Snapshot current;

	private ClimateContext() {
	}

	public static void set(Snapshot snapshot) {
		current = snapshot;
	}

	/** Null when no seasonal world is loaded. */
	public static Snapshot get() {
		return current;
	}

	public static ClimateType climateOf(RegistryEntry<Biome> entry) {
		Biome biome = entry.value();
		String path = entry.getKey().map(key -> key.getValue().getPath()).orElse("");
		return ClimateType.classify(biome.getTemperature(), biome.hasPrecipitation(), path);
	}

	/** Seasonal temperature without weather, used where only the biome object is known. */
	public static float biomeTemperature(Biome biome, Snapshot snapshot) {
		ClimateType climate = ClimateType.classify(biome.getTemperature(), biome.hasPrecipitation(), "");
		return TemperatureModel.seasonalMean(climate, snapshot.season(), snapshot.progress());
	}
}
