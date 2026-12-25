package pl.realisticseasons.core;

/** Seasonal growth of crops and saplings. */
public final class GrowthModel {
	public enum Plant {
		// spring, summer, autumn, winter; coldest temperature at which it still grows
		WHEAT(1.0f, 0.9f, 0.7f, 0.25f, 3),
		CARROT(1.0f, 0.7f, 0.9f, 0.1f, 4),
		POTATO(1.0f, 0.8f, 0.8f, 0.05f, 5),
		BEETROOT(0.8f, 0.6f, 1.0f, 0.3f, 2),
		WARM_LOVING(0.6f, 1.0f, 0.5f, 0.0f, 12),
		SAPLING(1.0f, 0.8f, 0.3f, 0.0f, 5),
		OTHER(1.0f, 1.0f, 0.7f, 0.15f, 4);

		private final float[] season;
		private final float minTemperature;

		Plant(float spring, float summer, float autumn, float winter, float minTemperature) {
			this.season = new float[] {spring, summer, autumn, winter};
			this.minTemperature = minTemperature;
		}
	}

	private GrowthModel() {
	}

	/**
	 * Probability that a vanilla growth tick is allowed.
	 *
	 * @param irrigated farmland next to water, immune to drought
	 */
	public static float chance(Plant plant, Season season, float temperature, float soilMoisture,
			boolean irrigated, boolean greenhouse) {
		float chance = plant.season[season.ordinal()];
		if (greenhouse) {
			chance = Math.max(chance, 0.8f);
			temperature = Math.max(temperature, 18);
		}
		if (temperature < plant.minTemperature) {
			return 0;
		}
		if (temperature > 36) {
			chance *= 0.4f;
		}
		if (!irrigated) {
			chance *= 0.25f + 0.75f * Math.min(1, soilMoisture / 0.45f);
		}
		return Math.max(0, Math.min(1, chance));
	}
}
