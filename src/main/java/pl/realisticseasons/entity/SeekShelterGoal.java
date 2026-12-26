package pl.realisticseasons.entity;

import java.util.EnumSet;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import pl.realisticseasons.ClimateContext;
import pl.realisticseasons.config.ConfigManager;
import pl.realisticseasons.core.ClimateType;
import pl.realisticseasons.core.TemperatureModel;
import pl.realisticseasons.core.Weather;

/** Animals walk under a roof or tree in storms, frost and heat. */
public class SeekShelterGoal extends Goal {
	private final AnimalEntity animal;
	private BlockPos shelter;
	private int cooldown;

	public SeekShelterGoal(AnimalEntity animal) {
		this.animal = animal;
		setControls(EnumSet.of(Goal.Control.MOVE));
	}

	@Override
	public boolean canStart() {
		if (cooldown-- > 0) {
			return false;
		}
		World world = animal.getEntityWorld();
		cooldown = 40 + world.getRandom().nextInt(60);
		ClimateContext.Snapshot snapshot = ClimateContext.get();
		if (snapshot == null || !ConfigManager.get().animalBehaviour || world.getRegistryKey() != World.OVERWORLD) {
			return false;
		}
		BlockPos pos = animal.getBlockPos();
		if (!world.isSkyVisible(pos)) {
			return false;
		}
		ClimateType climate = ClimateContext.climateOf(world.getBiome(pos));
		float temperature = TemperatureModel.ambient(climate, snapshot.season(), snapshot.progress(),
				snapshot.timeOfDay(), pos.getY(), snapshot.weather(), snapshot.day());
		Weather local = snapshot.weather().localise(snapshot.season(), temperature, climate);
		boolean bad = local == Weather.THUNDERSTORM || local == Weather.BLIZZARD || local == Weather.HAIL
				|| local == Weather.DOWNPOUR || temperature < -12 || temperature > 34;
		if (!bad) {
			return false;
		}
		shelter = find(world, pos);
		return shelter != null;
	}

	private static BlockPos find(World world, BlockPos from) {
		Random random = world.getRandom();
		for (int i = 0; i < 24; i++) {
			BlockPos candidate = from.add(random.nextInt(21) - 10, random.nextInt(7) - 3, random.nextInt(21) - 10);
			BlockPos below = candidate.down();
			if (world.isPosLoaded(candidate) && !world.isSkyVisible(candidate) && world.getBlockState(candidate).isAir()
					&& world.getBlockState(below).isSideSolidFullSquare(world, below, Direction.UP)) {
				return candidate;
			}
		}
		return null;
	}

	@Override
	public void start() {
		animal.getNavigation().startMovingTo(shelter.getX() + 0.5, shelter.getY(), shelter.getZ() + 0.5, 1.15);
	}

	@Override
	public boolean shouldContinue() {
		return !animal.getNavigation().isIdle();
	}
}
