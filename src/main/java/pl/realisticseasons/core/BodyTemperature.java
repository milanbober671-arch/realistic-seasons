package pl.realisticseasons.core;

/** Simplified human thermoregulation, updated once per second. */
public final class BodyTemperature {
	public static final float NORMAL = 37.0f;

	public enum Stage {
		SEVERE_HYPOTHERMIA(0.25f), HYPOTHERMIA(0.5f), CHILLY(0.75f), COMFORTABLE(1.0f),
		WARM(0.75f), HEAT_EXHAUSTION(0.5f), HEATSTROKE(0.25f);

		/** Multiplier applied to natural healing. */
		public final float healing;

		Stage(float healing) {
			this.healing = healing;
		}

		public static Stage of(float body) {
			if (body <= 33.0f) return SEVERE_HYPOTHERMIA;
			if (body <= 35.0f) return HYPOTHERMIA;
			if (body <= 36.0f) return CHILLY;
			if (body < 37.8f) return COMFORTABLE;
			if (body < 39.0f) return WARM;
			if (body < 40.5f) return HEAT_EXHAUSTION;
			return HEATSTROKE;
		}
	}

	/**
	 * @param ambient    air temperature at the player
	 * @param heat       degrees added by nearby heat sources
	 * @param insulation degrees of extra cold tolerance from clothing
	 * @param cooling    degrees of extra heat tolerance from clothing
	 */
	public record Conditions(float ambient, float heat, float insulation, float cooling, boolean wet,
			boolean inWater, boolean exerting) {
	}

	private BodyTemperature() {
	}

	public static float target(Conditions c, double strength) {
		float effective = c.ambient() + c.heat() + (c.exerting() ? 3 : 0);
		if (c.inWater()) {
			effective = Math.max(1, Math.min(22, c.ambient() * 0.6f)) - 4 + c.heat() * 0.2f;
		} else if (c.wet()) {
			effective -= 6;
		}
		// Clothing loses most of its insulation when soaked through.
		float insulation = c.inWater() ? c.insulation() * 0.25f : c.insulation();
		float low = 12 - insulation;
		float high = 28 + c.cooling() - insulation * 0.3f;
		float deviation = 0;
		if (effective < low) {
			deviation = (effective - low) * 0.14f;
		} else if (effective > high) {
			deviation = (effective - high) * 0.2f;
		}
		return clamp(NORMAL + (float) (deviation * strength));
	}

	public static float step(float body, Conditions c, double strength) {
		float target = target(c, strength);
		// The body recovers towards normal faster than it drifts away from it.
		boolean recovering = Math.abs(target - NORMAL) < Math.abs(body - NORMAL);
		float rate = recovering ? 0.03f : 0.012f;
		return clamp(body + (target - body) * rate);
	}

	private static float clamp(float v) {
		return Math.max(30.0f, Math.min(43.0f, v));
	}
}
