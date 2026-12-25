package pl.realisticseasons.core;

/** Seasonal vegetation tint. Colours are 0xRRGGBB. */
public final class ColorModel {
	private static final int[] AUTUMN = {0xD8B022, 0xD9791A, 0xB8361C, 0xC9961E, 0xA85A1C};
	private static final int BROWN = 0x7C5A2E;
	private static final int WINTER_LEAF = 0x6E6648;
	private static final int FRESH = 0x72C63C;
	private static final int WINTER_GRASS = 0x97936A;
	private static final int DRY_GRASS = 0xBCA548;
	private static final int AUTUMN_GRASS = 0xAE9A45;

	private ColorModel() {
	}

	/**
	 * @param treeNoise 0..1, constant for one tree: picks its autumn colour and
	 *                  how early it turns
	 */
	public static int foliage(int base, Season season, float progress, float treeNoise) {
		return switch (season) {
			case SPRING -> {
				int young = mix(base, FRESH, 0.45f);
				if (progress < 0.3f) {
					yield mix(WINTER_LEAF, young, smooth((progress - treeNoise * 0.12f) / 0.18f));
				}
				yield mix(young, base, smooth((progress - 0.6f) / 0.4f));
			}
			case SUMMER -> base;
			case AUTUMN -> {
				int target = AUTUMN[(int) (treeNoise * 997) % AUTUMN.length];
				float turned = smooth((progress - treeNoise * 0.3f) / 0.35f);
				int colour = mix(base, target, turned);
				yield mix(colour, BROWN, smooth((progress - 0.75f) / 0.25f));
			}
			case WINTER -> mix(BROWN, WINTER_LEAF, smooth(progress / 0.3f));
		};
	}

	public static int grass(int base, Season season, float progress, float soilMoisture) {
		int colour = switch (season) {
			case SPRING -> {
				int young = mix(base, FRESH, 0.35f);
				if (progress < 0.3f) {
					yield mix(WINTER_GRASS, young, smooth(progress / 0.3f));
				}
				yield mix(young, base, smooth((progress - 0.6f) / 0.4f));
			}
			case SUMMER -> base;
			case AUTUMN -> {
				int late = mix(base, AUTUMN_GRASS, 0.65f);
				yield mix(mix(base, late, smooth(progress / 0.6f)), WINTER_GRASS, smooth((progress - 0.75f) / 0.25f));
			}
			case WINTER -> WINTER_GRASS;
		};
		float drought = smooth((0.35f - soilMoisture) / 0.3f);
		return season == Season.WINTER ? colour : mix(colour, DRY_GRASS, drought * 0.85f);
	}

	public static int mix(int a, int b, float t) {
		t = Math.max(0, Math.min(1, t));
		int r = Math.round(((a >> 16) & 255) + (((b >> 16) & 255) - ((a >> 16) & 255)) * t);
		int g = Math.round(((a >> 8) & 255) + (((b >> 8) & 255) - ((a >> 8) & 255)) * t);
		int bl = Math.round((a & 255) + ((b & 255) - (a & 255)) * t);
		return (r << 16) | (g << 8) | bl;
	}

	private static float smooth(float t) {
		t = Math.max(0, Math.min(1, t));
		return t * t * (3 - 2 * t);
	}
}
