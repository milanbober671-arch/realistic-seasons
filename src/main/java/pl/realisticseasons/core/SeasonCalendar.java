package pl.realisticseasons.core;

/**
 * Pure calendar arithmetic. A "position" is the number of ticks elapsed since
 * spring, day 1, dawn of year 0.
 */
public final class SeasonCalendar {
	public static final long TICKS_PER_DAY = 24000L;

	/**
	 * @param day    1-based day inside the season
	 * @param length length of the season in days
	 */
	public record SeasonDate(Season season, int day, int length, long ticksRemaining, long year, float progress) {
		/** Full days left after the current one, so day 18/30 reports 12. */
		public int daysRemaining() {
			return length - day;
		}
	}

	private SeasonCalendar() {
	}

	public static long yearTicks(int[] lengths) {
		return (long) (lengths[0] + lengths[1] + lengths[2] + lengths[3]) * TICKS_PER_DAY;
	}

	public static long startOf(Season season, int[] lengths) {
		long days = 0;
		for (int i = 0; i < season.ordinal(); i++) {
			days += lengths[i];
		}
		return days * TICKS_PER_DAY;
	}

	public static SeasonDate at(long position, int[] lengths) {
		long yearLength = yearTicks(lengths);
		long year = Math.floorDiv(position, yearLength);
		long inYear = Math.floorMod(position, yearLength);
		for (Season season : Season.values()) {
			long seasonTicks = lengths[season.ordinal()] * TICKS_PER_DAY;
			if (inYear < seasonTicks) {
				int day = (int) (inYear / TICKS_PER_DAY) + 1;
				return new SeasonDate(season, day, lengths[season.ordinal()], seasonTicks - inYear, year,
						(float) ((double) inYear / seasonTicks));
			}
			inYear -= seasonTicks;
		}
		throw new IllegalStateException("position outside year: " + position);
	}

	/** Position at day 1 of {@code target} in the current year, keeping the time of day. */
	public static long jumpTo(long position, Season target, int[] lengths, long timeOfDay) {
		long year = Math.floorDiv(position, yearTicks(lengths));
		return year * yearTicks(lengths) + startOf(target, lengths) + Math.floorMod(timeOfDay, TICKS_PER_DAY);
	}

	/** The same year, season, day and time of day under different season lengths. */
	public static long remap(long position, int[] from, int[] to) {
		SeasonDate date = at(position, from);
		long day = Math.min(date.day(), to[date.season().ordinal()]) - 1;
		return date.year() * yearTicks(to) + startOf(date.season(), to) + day * TICKS_PER_DAY
				+ Math.floorMod(position, TICKS_PER_DAY);
	}

	/**
	 * How many ticks the calendar should move when the world clock changes from
	 * {@code previous} to {@code current}. Setting the clock backwards (for
	 * example /time set day) advances to the next matching time of day.
	 */
	public static long advance(long previous, long current) {
		long delta = current - previous;
		return delta >= 0 ? delta : Math.floorMod(delta, TICKS_PER_DAY);
	}
}
