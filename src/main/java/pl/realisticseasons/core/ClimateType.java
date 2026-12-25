package pl.realisticseasons.core;

/**
 * Climate zones with mean air temperature (Celsius) at the middle of each season
 * and the amplitude of the day/night cycle.
 */
public enum ClimateType {
	SNOWY(-7, 6, -8, -22, 4),
	COLD(3, 17, 4, -13, 5),
	TEMPERATE(11, 25, 10, -5, 6),
	WARM(20, 31, 21, 11, 7),
	TROPICAL(27, 31, 27, 23, 3),
	ARID(27, 42, 28, 13, 12);

	private final float[] seasonal;
	public final float dailyAmplitude;

	ClimateType(float spring, float summer, float autumn, float winter, float dailyAmplitude) {
		this.seasonal = new float[] {spring, summer, autumn, winter};
		this.dailyAmplitude = dailyAmplitude;
	}

	public float seasonalMean(Season season) {
		return seasonal[season.ordinal()];
	}

	/** Classifies a biome from its vanilla data. */
	public static ClimateType classify(float baseTemperature, boolean precipitation, String biomePath) {
		if (biomePath.contains("jungle") || biomePath.contains("mangrove")) {
			return TROPICAL;
		}
		if (!precipitation) {
			return baseTemperature >= 1.0f ? ARID : TEMPERATE;
		}
		if (baseTemperature < 0.15f) {
			return SNOWY;
		}
		if (baseTemperature < 0.45f) {
			return COLD;
		}
		if (baseTemperature < 0.95f) {
			return TEMPERATE;
		}
		return WARM;
	}
}
