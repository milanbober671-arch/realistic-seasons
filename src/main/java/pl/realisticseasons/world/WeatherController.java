package pl.realisticseasons.world;

import java.util.Random;
import net.minecraft.server.world.ServerWorld;
import pl.realisticseasons.core.Season;
import pl.realisticseasons.core.SeasonConfig;
import pl.realisticseasons.core.Weather;
import pl.realisticseasons.core.WeatherModel;

public final class WeatherController {
	private static final Random RANDOM = new Random();
	/** Seconds during which vanilla rain is still fading after we changed it. */
	private static int settling;

	private WeatherController() {
	}

	/** Called once per second. */
	static void update(ServerWorld world, SeasonState state, Season season, SeasonConfig config) {
		if (!config.customWeather) {
			state.weather = vanilla(world, season);
		} else {
			state.weatherTicks -= 20;
			if (state.weatherTicks <= 0 || !state.weather.allowedIn(season)) {
				WeatherModel.Pick pick = WeatherModel.next(season, state.weather, RANDOM, config.weatherIntensity);
				apply(world, state, pick.weather(), pick.duration());
			} else if (settling > 0) {
				settling--;
			} else if (world.isRaining() != state.weather.precipitates()) {
				// Somebody used /weather or slept through the night.
				Weather adopted = vanilla(world, season);
				state.weather = adopted;
				state.weatherTicks = WeatherModel.duration(adopted, RANDOM);
			}
		}
		float target = WeatherModel.windTarget(state.weather, season);
		float gust = (RANDOM.nextFloat() - 0.5f) * 0.12f;
		state.wind = Math.max(0, Math.min(1, state.wind + (target - state.wind) * 0.05f + gust));
		state.windAngle += (RANDOM.nextFloat() - 0.5f) * 0.1f;
	}

	/** The seasonal counterpart of what vanilla is doing. */
	private static Weather vanilla(ServerWorld world, Season season) {
		boolean winter = season == Season.WINTER;
		if (world.isThundering()) {
			return winter ? Weather.BLIZZARD : Weather.THUNDERSTORM;
		}
		if (world.isRaining()) {
			return winter ? Weather.SNOW : Weather.RAIN;
		}
		return Weather.CLEAR;
	}

	public static void apply(ServerWorld world, SeasonState state, Weather weather, int duration) {
		state.weather = weather;
		state.weatherTicks = duration;
		boolean rain = weather.precipitates();
		boolean thunder = weather == Weather.THUNDERSTORM || weather == Weather.HAIL;
		world.setWeather(rain ? 0 : duration + 200, rain ? duration + 200 : 0, rain, thunder);
		settling = 10;
		state.markDirty();
	}
}
