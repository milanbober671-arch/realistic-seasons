package pl.realisticseasons.core;

/** World/server settings. Serialised to config/realisticseasons.json with Gson. */
public final class SeasonConfig {
	public int springLengthDays = 30;
	public int summerLengthDays = 30;
	public int autumnLengthDays = 30;
	public int winterLengthDays = 30;
	/** Season a newly created world starts in. */
	public String startingSeason = "spring";

	public boolean customWeather = true;
	public boolean snowAccumulation = true;
	public boolean waterFreezing = true;
	public boolean iceGlaze = true;
	public boolean puddles = true;
	public boolean fallenLeaves = true;
	public boolean seasonalFlowers = true;
	public boolean soilMoisture = true;
	public boolean cropSeasons = true;
	public boolean animalBehaviour = true;
	public boolean bodyTemperature = true;
	public boolean temperatureDamage = true;

	/** 0 disables severe weather, 2 doubles its frequency. */
	public double weatherIntensity = 1.0;
	/** Multiplier for leaf litter placed by falling leaves. */
	public double leafFallAmount = 1.0;
	/** Multiplier for how strongly ambient temperature affects the body. */
	public double temperatureEffectStrength = 1.0;
	public int maxSnowLayers = 5;
	/** Random surface columns simulated per player per tick. Lower this on weak servers. */
	public int surfaceSamplesPerTick = 48;
	public int simulationRadiusChunks = 5;

	public int length(Season season) {
		return switch (season) {
			case SPRING -> springLengthDays;
			case SUMMER -> summerLengthDays;
			case AUTUMN -> autumnLengthDays;
			case WINTER -> winterLengthDays;
		};
	}

	public void setLength(Season season, int days) {
		switch (season) {
			case SPRING -> springLengthDays = days;
			case SUMMER -> summerLengthDays = days;
			case AUTUMN -> autumnLengthDays = days;
			case WINTER -> winterLengthDays = days;
		}
		sanitize();
	}

	public int[] lengths() {
		return new int[] {springLengthDays, summerLengthDays, autumnLengthDays, winterLengthDays};
	}

	public SeasonConfig sanitize() {
		springLengthDays = clamp(springLengthDays, 1, 1000);
		summerLengthDays = clamp(summerLengthDays, 1, 1000);
		autumnLengthDays = clamp(autumnLengthDays, 1, 1000);
		winterLengthDays = clamp(winterLengthDays, 1, 1000);
		startingSeason = Season.fromKey(startingSeason, Season.SPRING).key();
		weatherIntensity = clamp(weatherIntensity, 0, 2);
		leafFallAmount = clamp(leafFallAmount, 0, 3);
		temperatureEffectStrength = clamp(temperatureEffectStrength, 0, 2);
		maxSnowLayers = clamp(maxSnowLayers, 1, 8);
		surfaceSamplesPerTick = clamp(surfaceSamplesPerTick, 0, 512);
		simulationRadiusChunks = clamp(simulationRadiusChunks, 1, 10);
		return this;
	}

	private static int clamp(int v, int min, int max) {
		return Math.max(min, Math.min(max, v));
	}

	private static double clamp(double v, double min, double max) {
		return Double.isNaN(v) ? min : Math.max(min, Math.min(max, v));
	}
}
