package pl.realisticseasons.core;

import java.util.Locale;

public enum Weather {
	CLEAR, CLOUDY, FOG, DRIZZLE, RAIN, DOWNPOUR, THUNDERSTORM, HAIL, FREEZING_RAIN, SNOW, BLIZZARD, HEATWAVE;

	public String key() {
		return name().toLowerCase(Locale.ROOT);
	}

	public static Weather byId(int id) {
		return id >= 0 && id < values().length ? values()[id] : CLEAR;
	}

	public boolean precipitates() {
		return switch (this) {
			case DRIZZLE, RAIN, DOWNPOUR, THUNDERSTORM, HAIL, FREEZING_RAIN, SNOW, BLIZZARD -> true;
			default -> false;
		};
	}

	/** Relative amount of water reaching the ground. */
	public float wetness() {
		return switch (this) {
			case DRIZZLE -> 0.3f;
			case RAIN, FREEZING_RAIN, SNOW -> 0.7f;
			case HAIL -> 0.5f;
			case DOWNPOUR, THUNDERSTORM, BLIZZARD -> 1.0f;
			default -> 0;
		};
	}

	/**
	 * The sky state is shared by the whole world; what a given place experiences
	 * depends on its own temperature and climate.
	 */
	public Weather localise(float temperature, ClimateType climate) {
		if (climate == ClimateType.ARID && precipitates()) {
			return CLOUDY;
		}
		return switch (this) {
			case DRIZZLE, RAIN -> temperature <= 0 ? SNOW : this;
			case DOWNPOUR, THUNDERSTORM -> temperature <= 0 ? BLIZZARD : this;
			case SNOW -> temperature > 2 ? RAIN : this;
			case BLIZZARD -> temperature > 2 ? DOWNPOUR : this;
			case HAIL -> temperature < 8 ? (temperature <= 0 ? SNOW : RAIN) : this;
			case FREEZING_RAIN -> temperature > 1.5f ? RAIN : (temperature < -8 ? SNOW : this);
			case HEATWAVE -> temperature < 20 ? CLEAR : this;
			default -> this;
		};
	}
}
