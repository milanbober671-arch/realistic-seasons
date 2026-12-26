package pl.realisticseasons.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;

class SimulationTest {
	private static final int[] LENGTHS = {30, 30, 30, 30};
	private static final long DAY = SeasonCalendar.TICKS_PER_DAY;

	@Test
	void allFourSeasonsFollowEachOther() {
		for (int i = 0; i < 8; i++) {
			SeasonCalendar.SeasonDate date = SeasonCalendar.at(i * 30 * DAY, LENGTHS);
			assertEquals(Season.values()[i % 4], date.season());
			assertEquals(1, date.day());
			assertEquals(i / 4, date.year());
		}
	}

	@Test
	void counterMatchesSpecExample() {
		long position = SeasonCalendar.startOf(Season.AUTUMN, LENGTHS) + 17 * DAY;
		SeasonCalendar.SeasonDate date = SeasonCalendar.at(position, LENGTHS);
		assertEquals(18, date.day());
		assertEquals(12, date.daysRemaining());
		assertEquals(13 * DAY, date.ticksRemaining());
		assertEquals(Season.WINTER, date.season().next());
	}

	@Test
	void customLengthsAreRespected() {
		int[] lengths = {1, 2, 3, 4};
		assertEquals(Season.SUMMER, SeasonCalendar.at(DAY, lengths).season());
		assertEquals(Season.WINTER, SeasonCalendar.at(10 * DAY - 1, lengths).season());
		assertEquals(Season.SPRING, SeasonCalendar.at(10 * DAY, lengths).season());
	}

	@Test
	void changingLengthsKeepsSeasonDayAndHour() {
		long position = SeasonCalendar.startOf(Season.AUTUMN, LENGTHS) + 17 * DAY + 6000;
		int[] shorter = {10, 10, 10, 10};
		SeasonCalendar.SeasonDate date = SeasonCalendar.at(SeasonCalendar.remap(position, LENGTHS, shorter), shorter);
		assertEquals(Season.AUTUMN, date.season());
		assertEquals(10, date.day());
		int[] longer = {50, 60, 70, 80};
		long moved = SeasonCalendar.remap(position, LENGTHS, longer);
		assertEquals(18, SeasonCalendar.at(moved, longer).day());
		assertEquals(6000, moved % DAY);
	}

	@Test
	void jumpKeepsTimeOfDay() {
		long position = SeasonCalendar.jumpTo(5 * DAY, Season.WINTER, LENGTHS, 6000);
		SeasonCalendar.SeasonDate date = SeasonCalendar.at(position, LENGTHS);
		assertEquals(Season.WINTER, date.season());
		assertEquals(1, date.day());
		assertEquals(6000, position % DAY);
	}

	@Test
	void turningClockBackNeverRewindsTheCalendar() {
		assertEquals(100, SeasonCalendar.advance(1000, 1100));
		assertEquals(DAY - 12000, SeasonCalendar.advance(13000, 1000));
	}

	@Test
	void temperatureIsContinuousOverTheYear() {
		float previous = TemperatureModel.seasonalMean(ClimateType.TEMPERATE, Season.SPRING, 0);
		for (Season season : Season.values()) {
			for (int step = 0; step <= 100; step++) {
				float now = TemperatureModel.seasonalMean(ClimateType.TEMPERATE, season, step / 100f);
				assertTrue(Math.abs(now - previous) < 0.5f, season + " " + step);
				previous = now;
			}
		}
		assertTrue(TemperatureModel.seasonalMean(ClimateType.TEMPERATE, Season.WINTER, 0.5f) < 0);
		assertTrue(TemperatureModel.seasonalMean(ClimateType.TEMPERATE, Season.SUMMER, 0.5f) > 20);
	}

	@Test
	void rainAndSnowNeverMix() {
		for (ClimateType climate : ClimateType.values()) {
			if (climate == ClimateType.ARID) {
				continue;
			}
			// Winter gives snow at any temperature, the other seasons rain.
			assertEquals(Weather.SNOW, Weather.SNOW.localise(Season.WINTER, 8, climate));
			assertEquals(Weather.SNOW, Weather.RAIN.localise(Season.WINTER, 8, climate));
			assertEquals(Weather.RAIN, Weather.RAIN.localise(Season.AUTUMN, -8, climate));
		}
		assertEquals(Weather.CLOUDY, Weather.RAIN.localise(Season.SUMMER, 20, ClimateType.ARID));
		for (Weather weather : Weather.values()) {
			assertTrue(weather.fallsAsSnow(Season.WINTER) == (weather != Weather.FREEZING_RAIN));
			assertTrue(!weather.fallsAsSnow(Season.SPRING) && !weather.fallsAsSnow(Season.AUTUMN));
		}
	}

	@Test
	void everyWeatherBelongsToItsSeasons() {
		for (Season season : Season.values()) {
			for (Weather weather : Weather.values()) {
				assertTrue(weather.allowedIn(season) == (WeatherModel.weight(season, weather, 1) > 0),
						season + " " + weather);
			}
		}
		assertTrue(!Weather.RAIN.allowedIn(Season.WINTER) && !Weather.SNOW.allowedIn(Season.SUMMER));
		assertTrue(Weather.BLIZZARD.allowedIn(Season.WINTER) && Weather.WIND.allowedIn(Season.AUTUMN));
	}

	@Test
	void weatherRespectsSeasonAndIntensity() {
		Random random = new Random(1);
		Weather previous = Weather.CLEAR;
		for (int i = 0; i < 5000; i++) {
			WeatherModel.Pick pick = WeatherModel.next(Season.WINTER, previous, random, 1.0);
			assertTrue(pick.weather() != Weather.HEATWAVE && pick.weather() != Weather.RAIN);
			assertTrue(pick.duration() > 0);
			previous = pick.weather();
		}
		for (int i = 0; i < 2000; i++) {
			assertTrue(!WeatherModel.isSevere(WeatherModel.next(Season.SUMMER, previous, random, 0).weather()));
		}
	}

	@Test
	void coldHurtsAndClothingProtects() {
		var naked = new BodyTemperature.Conditions(-15, 0, 0, 0, false, false, false);
		var leather = new BodyTemperature.Conditions(-15, 0, 24, 0, false, false, false);
		var campfire = new BodyTemperature.Conditions(-15, 25, 0, 0, false, false, false);
		float a = 37, b = 37, c = 37;
		for (int second = 0; second < 600; second++) {
			a = BodyTemperature.step(a, naked, 1);
			b = BodyTemperature.step(b, leather, 1);
			c = BodyTemperature.step(c, campfire, 1);
		}
		assertTrue(a < 33.5f, "naked " + a);
		assertTrue(b > 36, "leather " + b);
		assertTrue(c > 36.5f, "campfire " + c);
	}

	@Test
	void heatOverheatsAndCoolingHelps() {
		var sun = new BodyTemperature.Conditions(44, 0, 0, 0, false, false, false);
		var hat = new BodyTemperature.Conditions(44, 0, 0, 8, false, false, false);
		assertTrue(BodyTemperature.target(sun, 1) > 39);
		assertTrue(BodyTemperature.target(hat, 1) < BodyTemperature.target(sun, 1));
		assertEquals(37f, BodyTemperature.target(sun, 0));
	}

	@Test
	void snowAccumulatesAndMelts() {
		float depth = 0;
		depth = GroundModel.snowDepth(depth, Weather.BLIZZARD, -10, 5, 600);
		assertEquals(5f, depth);
		assertTrue(GroundModel.targetLayers(depth, 0.5f, 0, 5) >= 4);
		assertEquals(0, GroundModel.targetLayers(0, 1, 2, 5));
		depth = GroundModel.snowDepth(depth, Weather.CLEAR, 10, 5, 3000);
		assertEquals(0f, depth);
	}

	@Test
	void droughtSlowsCropsButIrrigationHelps() {
		float dry = GrowthModel.chance(GrowthModel.Plant.WHEAT, Season.SUMMER, 30, 0.02f, false, false);
		float wet = GrowthModel.chance(GrowthModel.Plant.WHEAT, Season.SUMMER, 30, 0.02f, true, false);
		assertTrue(dry < wet);
		assertEquals(0f, GrowthModel.chance(GrowthModel.Plant.POTATO, Season.WINTER, -5, 1, true, false));
		assertTrue(GrowthModel.chance(GrowthModel.Plant.POTATO, Season.WINTER, -5, 1, true, true) > 0.5f);
	}

	@Test
	void autumnTurnsLeavesGradually() {
		int green = 0x48B518;
		assertEquals(green, ColorModel.foliage(green, Season.AUTUMN, 0, 0.5f));
		assertTrue(ColorModel.foliage(green, Season.AUTUMN, 0.6f, 0.1f) != green);
		assertEquals(ColorModel.foliage(green, Season.AUTUMN, 1, 0.3f), ColorModel.foliage(green, Season.WINTER, 0, 0.3f));
		assertEquals(ColorModel.foliage(green, Season.SPRING, 1, 0.3f), green);
	}

	@Test
	void configIsSanitised() {
		SeasonConfig config = new SeasonConfig();
		config.springLengthDays = -3;
		config.maxSnowLayers = 40;
		config.startingSeason = "nonsense";
		config.sanitize();
		assertEquals(1, config.springLengthDays);
		assertEquals(8, config.maxSnowLayers);
		assertEquals("spring", config.startingSeason);
	}
}
