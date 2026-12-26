package pl.realisticseasons.core;

public final class TemperatureModel {
	private TemperatureModel() {
	}

	/**
	 * Mean temperature that changes continuously over the year: the table values
	 * are reached in the middle of each season and interpolated in between.
	 */
	public static float seasonalMean(ClimateType climate, Season season, float progress) {
		Season from;
		float t;
		if (progress >= 0.5f) {
			from = season;
			t = progress - 0.5f;
		} else {
			from = Season.values()[(season.ordinal() + 3) % 4];
			t = progress + 0.5f;
		}
		float a = climate.seasonalMean(from);
		float b = climate.seasonalMean(from.next());
		return a + (b - a) * t;
	}

	/** Day/night offset; warmest at 14:00 (tick 8000), coldest at 02:00 (tick 20000). */
	public static float diurnal(ClimateType climate, long timeOfDay) {
		double phase = (Math.floorMod(timeOfDay, SeasonCalendar.TICKS_PER_DAY) - 8000) / 24000.0 * Math.PI * 2;
		return (float) (Math.cos(phase) * climate.dailyAmplitude);
	}

	public static float weatherOffset(Weather weather) {
		return switch (weather) {
			case CLEAR -> 0;
			case CLOUDY, FOG -> -1.5f;
			case DRIZZLE -> -2;
			case RAIN, FREEZING_RAIN, SNOW -> -3;
			case DOWNPOUR, THUNDERSTORM -> -4;
			case HAIL -> -6;
			case BLIZZARD -> -8;
			case HEATWAVE -> 8;
			case WIND -> -2;
		};
	}

	/** Lapse rate above y=80. */
	public static float altitude(int y) {
		return y > 80 ? -(y - 80) * 0.065f : 0;
	}

	/** Surface air temperature before local heat sources. */
	public static float ambient(ClimateType climate, Season season, float progress, long timeOfDay, int y,
			Weather weather, long day) {
		float dayNoise = (Noise.hash((int) day, climate.ordinal(), 17) - 0.5f) * 4;
		return seasonalMean(climate, season, progress) + diurnal(climate, timeOfDay) + altitude(y)
				+ weatherOffset(weather) + dayNoise;
	}
}
