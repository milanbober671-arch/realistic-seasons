package pl.realisticseasons.core;

/** Snow cover and soil moisture of one climate zone. */
public final class GroundModel {
	private GroundModel() {
	}

	/**
	 * @param depth   current snow depth in layers
	 * @param seconds simulated time
	 */
	public static float snowDepth(float depth, Weather local, float temperature, int maxLayers, double seconds) {
		if (local == Weather.SNOW) {
			depth += (float) (seconds / 200.0);
		} else if (local == Weather.BLIZZARD) {
			depth += (float) (seconds / 90.0);
		} else if (temperature > 0) {
			float melt = temperature / 3000.0f;
			if (local.precipitates()) {
				melt *= 3; // rain on snow
			}
			depth -= (float) (melt * seconds);
		}
		return Math.max(0, Math.min(maxLayers, depth));
	}

	/**
	 * Layers a single column should hold.
	 *
	 * @param noise 0..1 patchiness, shifts slowly downwind
	 * @param drift extra layers on the lee side of obstacles
	 */
	public static int targetLayers(float depth, float noise, float drift, int maxLayers) {
		if (depth < 0.15f) {
			return 0;
		}
		float value = depth * (0.55f + 0.9f * noise) + drift * Math.min(1, depth);
		return Math.max(0, Math.min(maxLayers, (int) (value + 0.5f)));
	}

	public static float soilMoisture(float moisture, Weather local, float temperature, float wind, double seconds) {
		if (local.precipitates()) {
			moisture += (float) (local.wetness() * seconds / 900.0);
		} else if (temperature > 0) {
			float evaporation = (temperature / 25.0f) * (1 + wind) / 24000.0f;
			if (local == Weather.HEATWAVE) {
				evaporation *= 2.5f;
			}
			moisture -= (float) (evaporation * seconds);
		}
		return Math.max(0, Math.min(1, moisture));
	}
}
