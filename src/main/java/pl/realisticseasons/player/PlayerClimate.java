package pl.realisticseasons.player;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CampfireBlock;
import net.minecraft.block.FurnaceBlock;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import pl.realisticseasons.ClimateContext;
import pl.realisticseasons.RealisticSeasons;
import pl.realisticseasons.core.BodyTemperature;
import pl.realisticseasons.core.ClimateType;
import pl.realisticseasons.core.SeasonCalendar;
import pl.realisticseasons.core.SeasonConfig;
import pl.realisticseasons.core.TemperatureModel;
import pl.realisticseasons.core.Weather;
import pl.realisticseasons.network.ModNetworking;
import pl.realisticseasons.registry.ModItems;
import pl.realisticseasons.world.SeasonManager;
import pl.realisticseasons.world.SeasonState;

public final class PlayerClimate {
	public static final TagKey<Item> WARM_CLOTHING = TagKey.of(RegistryKeys.ITEM, RealisticSeasons.id("warm_clothing"));
	public static final TagKey<Item> COOLING_CLOTHING = TagKey.of(RegistryKeys.ITEM, RealisticSeasons.id("cooling_clothing"));
	private static final RegistryKey<DamageType> HYPOTHERMIA = damage("hypothermia");
	private static final RegistryKey<DamageType> HEATSTROKE = damage("heatstroke");
	private static final RegistryKey<DamageType> HAIL = damage("hail");
	private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
	private static int seconds;

	private PlayerClimate() {
	}

	private static RegistryKey<DamageType> damage(String name) {
		return RegistryKey.of(RegistryKeys.DAMAGE_TYPE, RealisticSeasons.id(name));
	}

	public static void reset(ServerPlayerEntity player) {
		SeasonState state = SeasonManager.state();
		if (state != null) {
			state.bodyTemperature.remove(player.getUuidAsString());
		}
	}

	public static BodyTemperature.Stage stageOf(ServerPlayerEntity player) {
		SeasonState state = SeasonManager.state();
		if (state == null) {
			return BodyTemperature.Stage.COMFORTABLE;
		}
		return BodyTemperature.Stage.of(state.bodyTemperature.getOrDefault(player.getUuidAsString(), BodyTemperature.NORMAL));
	}

	/** Called once per second. */
	public static void update(MinecraftServer server, SeasonState state, SeasonCalendar.SeasonDate date, SeasonConfig config) {
		seconds++;
		for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
			ServerWorld world = (ServerWorld) player.getEntityWorld();
			BlockPos pos = player.getBlockPos();
			ClimateType climate = ClimateContext.climateOf(world.getBiome(pos));
			boolean overworld = world.getRegistryKey() == World.OVERWORLD;
			boolean sky = overworld && world.isSkyVisible(pos.up());

			float ambient;
			Weather local = Weather.CLEAR;
			if (overworld) {
				ambient = TemperatureModel.ambient(climate, date.season(), date.progress(), world.getTimeOfDay(),
						pos.getY(), state.weather, SeasonManager.day());
				local = state.weather.localise(date.season(), ambient, climate);
				if (!sky && pos.getY() < world.getSeaLevel() - 10) {
					ambient = 12; // caves stay at a steady temperature
				}
			} else {
				ambient = world.getRegistryKey() == World.NETHER ? 45 : 8;
			}
			float heat = heatNearby(world, pos);

			float body = state.bodyTemperature.getOrDefault(player.getUuidAsString(), BodyTemperature.NORMAL);
			boolean exempt = player.isCreative() || player.isSpectator() || !config.bodyTemperature;
			if (exempt) {
				body = BodyTemperature.NORMAL;
			} else {
				float insulation = 0;
				float cooling = 0;
				for (EquipmentSlot slot : ARMOR) {
					ItemStack stack = player.getEquippedStack(slot);
					if (stack.isEmpty()) {
						continue;
					}
					if (stack.isOf(ModItems.FUR_HAT)) {
						insulation += 8;
					} else if (stack.isOf(ModItems.STRAW_HAT)) {
						cooling += 8;
					} else if (stack.isIn(WARM_CLOTHING)) {
						insulation += stack.isOf(Items.LEATHER_CHESTPLATE) ? 8 : 6;
					} else if (stack.isIn(COOLING_CLOTHING)) {
						cooling += 5;
					} else {
						insulation += 1;
						cooling -= 1.5f; // metal plates bake in the sun
					}
				}
				boolean rain = sky && local.precipitates() && local != Weather.SNOW && local != Weather.BLIZZARD;
				BodyTemperature.Conditions conditions = new BodyTemperature.Conditions(ambient, heat, insulation,
						cooling + (sky ? 0 : 4), rain || player.isTouchingWater(), player.isTouchingWater(), player.isSprinting());
				body = BodyTemperature.step(body, conditions, config.temperatureEffectStrength);
				afflict(world, player, BodyTemperature.Stage.of(body), config);
				if (config.customWeather && sky && local == Weather.HAIL && seconds % 3 == 0
						&& player.getEquippedStack(EquipmentSlot.HEAD).isEmpty()) {
					player.damage(world, world.getDamageSources().create(HAIL), 1.0f);
				}
			}
			state.bodyTemperature.put(player.getUuidAsString(), body);
			ModNetworking.send(player, ambient + heat, body, local, climate, state.soilMoisture[climate.ordinal()]);
		}
	}

	private static void afflict(ServerWorld world, ServerPlayerEntity player, BodyTemperature.Stage stage, SeasonConfig config) {
		switch (stage) {
			case SEVERE_HYPOTHERMIA -> {
				effect(player, StatusEffects.SLOWNESS, 1);
				effect(player, StatusEffects.WEAKNESS, 0);
				effect(player, StatusEffects.MINING_FATIGUE, 0);
			}
			case HYPOTHERMIA -> {
				effect(player, StatusEffects.SLOWNESS, 0);
				effect(player, StatusEffects.MINING_FATIGUE, 0);
			}
			case HEAT_EXHAUSTION -> {
				effect(player, StatusEffects.WEAKNESS, 0);
				effect(player, StatusEffects.HUNGER, 0);
			}
			case HEATSTROKE -> {
				effect(player, StatusEffects.SLOWNESS, 0);
				effect(player, StatusEffects.WEAKNESS, 1);
				effect(player, StatusEffects.NAUSEA, 0);
			}
			default -> {
			}
		}
		boolean deadly = stage == BodyTemperature.Stage.SEVERE_HYPOTHERMIA || stage == BodyTemperature.Stage.HEATSTROKE;
		if (deadly && config.temperatureDamage && seconds % 4 == 0) {
			player.damage(world, world.getDamageSources().create(
					stage == BodyTemperature.Stage.HEATSTROKE ? HEATSTROKE : HYPOTHERMIA), 1.0f);
		}
	}

	private static void effect(ServerPlayerEntity player,
			net.minecraft.registry.entry.RegistryEntry<net.minecraft.entity.effect.StatusEffect> type, int amplifier) {
		player.addStatusEffect(new StatusEffectInstance(type, 120, amplifier, true, false, true));
	}

	/** Degrees added by the strongest heat source within a few blocks. */
	private static float heatNearby(ServerWorld world, BlockPos center) {
		float best = 0;
		for (BlockPos pos : BlockPos.iterate(center.add(-3, -2, -3), center.add(3, 2, 3))) {
			BlockState state = world.getBlockState(pos);
			float power = 0;
			if (state.isOf(Blocks.CAMPFIRE) || state.isOf(Blocks.SOUL_CAMPFIRE)) {
				power = state.get(CampfireBlock.LIT) ? 28 : 0;
			} else if (state.isOf(Blocks.FURNACE) || state.isOf(Blocks.BLAST_FURNACE) || state.isOf(Blocks.SMOKER)) {
				power = state.get(FurnaceBlock.LIT) ? 16 : 0;
			} else if (state.isOf(Blocks.LAVA)) {
				power = 35;
			} else if (state.isOf(Blocks.FIRE) || state.isOf(Blocks.SOUL_FIRE)) {
				power = 25;
			} else if (state.isOf(Blocks.MAGMA_BLOCK)) {
				power = 12;
			} else if (state.isOf(Blocks.TORCH) || state.isOf(Blocks.WALL_TORCH) || state.isOf(Blocks.LANTERN)) {
				power = 4;
			}
			if (power > 0) {
				double distance = Math.sqrt(pos.getSquaredDistance(center));
				best = Math.max(best, (float) (power * Math.max(0, 1 - distance / 5.5)));
			}
		}
		return best;
	}
}
