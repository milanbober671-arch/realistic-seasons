package pl.realisticseasons.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateType;
import pl.realisticseasons.core.ClimateType;
import pl.realisticseasons.core.Weather;

/** Everything that must survive a restart; saved with the overworld. */
public class SeasonState extends PersistentState {
	public long position = -1;
	public long lastTimeOfDay;
	/** Season lengths the position was counted with; empty in saves older than 2.2. */
	public List<Integer> lengths = List.of();
	public Weather weather = Weather.CLEAR;
	public int weatherTicks;
	public float wind = 0.2f;
	public float windAngle;
	public float driftX;
	public float driftZ;
	public final float[] snowDepth = new float[ClimateType.values().length];
	public final float[] soilMoisture = new float[ClimateType.values().length];
	public final Map<String, Float> bodyTemperature = new HashMap<>();

	private static final Codec<SeasonState> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.LONG.fieldOf("position").forGetter(s -> s.position),
			Codec.LONG.fieldOf("lastTimeOfDay").forGetter(s -> s.lastTimeOfDay),
			Codec.INT.fieldOf("weather").forGetter(s -> s.weather.ordinal()),
			Codec.INT.fieldOf("weatherTicks").forGetter(s -> s.weatherTicks),
			Codec.FLOAT.fieldOf("wind").forGetter(s -> s.wind),
			Codec.FLOAT.fieldOf("windAngle").forGetter(s -> s.windAngle),
			Codec.FLOAT.listOf().fieldOf("snowDepth").forGetter(s -> list(s.snowDepth)),
			Codec.FLOAT.listOf().fieldOf("soilMoisture").forGetter(s -> list(s.soilMoisture)),
			Codec.unboundedMap(Codec.STRING, Codec.FLOAT).fieldOf("bodyTemperature").forGetter(s -> s.bodyTemperature),
			Codec.INT.listOf().optionalFieldOf("lengths", List.of()).forGetter(s -> s.lengths)
	).apply(instance, SeasonState::load));

	public static final PersistentStateType<SeasonState> TYPE =
			new PersistentStateType<>("realisticseasons_climate", SeasonState::new, CODEC, null);

	public SeasonState() {
		java.util.Arrays.fill(soilMoisture, 0.6f);
	}

	public static SeasonState get(ServerWorld overworld) {
		return overworld.getPersistentStateManager().getOrCreate(TYPE);
	}

	private static SeasonState load(long position, long lastTimeOfDay, int weather, int weatherTicks, float wind,
			float windAngle, List<Float> snow, List<Float> soil, Map<String, Float> bodies,
			List<Integer> lengths) {
		SeasonState state = new SeasonState();
		state.position = position;
		state.lastTimeOfDay = lastTimeOfDay;
		state.weather = Weather.byId(weather);
		state.weatherTicks = weatherTicks;
		state.wind = wind;
		state.windAngle = windAngle;
		for (int i = 0; i < state.snowDepth.length; i++) {
			if (i < snow.size()) state.snowDepth[i] = snow.get(i);
			if (i < soil.size()) state.soilMoisture[i] = soil.get(i);
		}
		state.bodyTemperature.putAll(bodies);
		state.lengths = lengths;
		return state;
	}

	private static List<Float> list(float[] values) {
		List<Float> result = new ArrayList<>(values.length);
		for (float value : values) {
			result.add(value);
		}
		return result;
	}
}
