package pl.realisticseasons.core;

import java.util.Random;

/** Seasonal weighted weather selection. */
public final class WeatherModel {
	/** Order matches {@link Weather}. */
	private static final int[][] WEIGHTS = {
		// clr cld fog drz rai dwn thu hai frz snw blz heat wind
		{30, 16, 8, 14, 18, 8, 5, 1, 0, 0, 0, 0, 6},    // spring
		{46, 12, 2, 4, 8, 3, 10, 4, 0, 0, 0, 11, 3},    // summer
		{24, 22, 16, 16, 14, 4, 3, 0, 0, 0, 0, 0, 14},  // autumn
		{28, 18, 8, 0, 0, 0, 0, 0, 7, 28, 11, 0, 6},    // winter
	};

	public record Pick(Weather weather, int duration) {
	}

	private WeatherModel() {
	}

	public static int weight(Season season, Weather weather, double intensity) {
		int base = WEIGHTS[season.ordinal()][weather.ordinal()] * 100;
		return isSevere(weather) ? (int) (base * intensity) : base;
	}

	public static boolean isSevere(Weather weather) {
		return switch (weather) {
			case DOWNPOUR, THUNDERSTORM, HAIL, FREEZING_RAIN, BLIZZARD, HEATWAVE -> true;
			default -> false;
		};
	}

	public static Pick next(Season season, Weather previous, Random random, double intensity) {
		int total = 0;
		for (Weather weather : Weather.values()) {
			if (weather != previous || !isSevere(weather)) {
				total += weight(season, weather, intensity);
			}
		}
		int roll = random.nextInt(Math.max(1, total));
		Weather chosen = Weather.CLEAR;
		for (Weather weather : Weather.values()) {
			if (weather == previous && isSevere(weather)) {
				continue;
			}
			roll -= weight(season, weather, intensity);
			if (roll < 0) {
				chosen = weather;
				break;
			}
		}
		return new Pick(chosen, duration(chosen, random));
	}

	public static int duration(Weather weather, Random random) {
		return switch (weather) {
			case CLEAR -> between(random, 6000, 20000);
			case CLOUDY -> between(random, 4000, 12000);
			case FOG -> between(random, 2000, 6000);
			case DRIZZLE, RAIN, SNOW -> between(random, 3000, 10000);
			case DOWNPOUR, THUNDERSTORM -> between(random, 2000, 6000);
			case HAIL -> between(random, 600, 1600);
			case FREEZING_RAIN -> between(random, 1500, 4000);
			case BLIZZARD -> between(random, 3000, 8000);
			case HEATWAVE -> between(random, 24000, 72000);
			case WIND -> between(random, 3000, 8000);
		};
	}

	/** Wind strength (0..1) the atmosphere drifts towards during this weather. */
	public static float windTarget(Weather weather, Season season) {
		float base = season == Season.AUTUMN ? 0.35f : season == Season.SUMMER ? 0.15f : 0.25f;
		return switch (weather) {
			case FOG, HEATWAVE -> 0.05f;
			case THUNDERSTORM, DOWNPOUR, HAIL -> 0.75f;
			case BLIZZARD -> 0.95f;
			case WIND -> 0.9f;
			case RAIN, FREEZING_RAIN -> base + 0.15f;
			default -> base;
		};
	}

	private static int between(Random random, int min, int max) {
		return min + random.nextInt(max - min + 1);
	}
}
