package pl.realisticseasons.core;

import java.util.Locale;

public enum Season {
	SPRING, SUMMER, AUTUMN, WINTER;

	public Season next() {
		return values()[(ordinal() + 1) % 4];
	}

	public String key() {
		return name().toLowerCase(Locale.ROOT);
	}

	public static Season fromKey(String key, Season fallback) {
		for (Season season : values()) {
			if (season.key().equalsIgnoreCase(key)) {
				return season;
			}
		}
		return fallback;
	}
}
