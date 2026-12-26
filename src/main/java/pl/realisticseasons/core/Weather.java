package pl.realisticseasons.core;

import java.util.Locale;

public enum Weather {
	CLEAR, CLOUDY, FOG, DRIZZLE, RAIN, DOWNPOUR, THUNDERSTORM, HAIL, FREEZING_RAIN, SNOW, BLIZZARD, HEATWAVE, WIND;

	public String key() {
		return name().toLowerCase(Locale.ROOT);
	}

	public static Weather byId(int id) {
		return id >= 0 && id < values().length ? values()[id] : CLEAR;
	}

	public static Weather fromKey(String key) {
		for (Weather weather : values()) {
			if (weather.key().equalsIgnoreCase(key)) {
				return weather;
			}
		}
		return null;
	}

	/** Each kind of weather belongs to certain seasons. */
	public boolean allowedIn(Season season) {
		return switch (this) {
			case CLEAR, CLOUDY, FOG, WIND -> true;
			case DRIZZLE, RAIN, DOWNPOUR, THUNDERSTORM -> season != Season.WINTER;
			case HAIL -> season == Season.SPRING || season == Season.SUMMER;
			case HEATWAVE -> season == Season.SUMMER;
			case FREEZING_RAIN, SNOW, BLIZZARD -> season == Season.WINTER;
		};
	}

	/**
	 * Whether the sky drops snow. The biome plays no part, so rain and snow are
	 * never seen side by side: winter means snow (except freezing rain), the
	 * other seasons mean rain.
	 */
	public boolean fallsAsSnow(Season season) {
		return season == Season.WINTER && this != FREEZING_RAIN;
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
	 * The sky state is shared by the whole world; deserts stay dry and a heatwave
	 * is only felt where it is warm enough.
	 */
	public Weather localise(Season season, float temperature, ClimateType climate) {
		if (climate == ClimateType.ARID && precipitates()) {
			return CLOUDY;
		}
		boolean winter = season == Season.WINTER;
		return switch (this) {
			// The first two cases happen in winter only when custom weather is off.
			case DRIZZLE, RAIN, HAIL -> winter ? SNOW : this;
			case DOWNPOUR, THUNDERSTORM -> winter ? BLIZZARD : this;
			case SNOW -> winter ? this : RAIN;
			case BLIZZARD -> winter ? this : DOWNPOUR;
			case HEATWAVE -> temperature < 20 ? CLEAR : this;
			default -> this;
		};
	}
}
