package pl.realisticseasons.core;

/** Small deterministic value noise, identical on server and client. */
public final class Noise {
	private Noise() {
	}

	/** Pseudo random value in [0, 1) for an integer lattice point. */
	public static float hash(int x, int y, int z) {
		int h = x * 374761393 + y * 1103515245 + z * 668265263;
		h = (h ^ (h >>> 13)) * 1274126177;
		h ^= h >>> 16;
		return (h & 0x7fffffff) / 2147483648.0f;
	}

	/** Smooth 2D noise in [0, 1) with features about {@code scale} blocks wide. */
	public static float smooth(double x, double z, double scale) {
		double sx = x / scale;
		double sz = z / scale;
		int x0 = (int) Math.floor(sx);
		int z0 = (int) Math.floor(sz);
		float fx = fade((float) (sx - x0));
		float fz = fade((float) (sz - z0));
		float a = hash(x0, 0, z0);
		float b = hash(x0 + 1, 0, z0);
		float c = hash(x0, 0, z0 + 1);
		float d = hash(x0 + 1, 0, z0 + 1);
		return (a + (b - a) * fx) * (1 - fz) + (c + (d - c) * fx) * fz;
	}

	private static float fade(float t) {
		return t * t * (3 - 2 * t);
	}
}
