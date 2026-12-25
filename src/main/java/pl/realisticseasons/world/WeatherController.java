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
			state.weather = world.isThundering() ? Weather.THUNDERSTORM : world.isRaining() ? Weather.RAIN : Weather.CLEAR;
		} else {
			state.weatherTicks -= 20;
			if (state.weatherTicks <= 0) {
				WeatherModel.Pick pick = WeatherModel.next(season, state.weather, RANDOM, config.weatherIntensity);
				apply(world, state, pick.weather(), pick.duration());
			} else if (settling > 0) {
				settling--;
			} else if (world.isRaining() != state.weather.precipitates()) {
				// Somebody used /weather or slept through the night.
				Weather adopted = world.isThundering() ? Weather.THUNDERSTORM : world.isRaining() ? Weather.RAIN : Weather.CLEAR;
				state.weather = adopted;
				state.weatherTicks = WeatherModel.duration(adopted, RANDOM);
			}
		}
		float target = WeatherModel.windTarget(state.weather, season);
		float gust = (RANDOM.nextFloat() - 0.5f) * 0.12f;
		state.wind = Math.max(0, Math.min(1, state.wind + (target - state.wind) * 0.05f + gust));
		state.windAngle += (RANDOM.nextFloat() - 0.5f) * 0.1f;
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
