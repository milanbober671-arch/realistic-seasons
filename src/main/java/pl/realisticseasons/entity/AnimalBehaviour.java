package pl.realisticseasons.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.AnimalEntity;
import pl.realisticseasons.mixin.MobEntityAccessor;

public final class AnimalBehaviour {
	private AnimalBehaviour() {
	}

	public static void attach(Entity entity) {
		if (entity instanceof AnimalEntity animal) {
			((MobEntityAccessor) animal).realisticseasons$getGoalSelector().add(3, new SeekShelterGoal(animal));
		}
	}
}
