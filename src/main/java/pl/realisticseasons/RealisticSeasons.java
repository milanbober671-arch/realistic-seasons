package pl.realisticseasons;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.realisticseasons.command.SeasonsCommand;
import pl.realisticseasons.config.ConfigManager;
import pl.realisticseasons.entity.AnimalBehaviour;
import pl.realisticseasons.network.ModNetworking;
import pl.realisticseasons.player.PlayerClimate;
import pl.realisticseasons.registry.ModBlocks;
import pl.realisticseasons.registry.ModItems;
import pl.realisticseasons.registry.ModParticles;
import pl.realisticseasons.registry.ModSounds;
import pl.realisticseasons.world.SeasonManager;

public class RealisticSeasons implements ModInitializer {
	public static final String MOD_ID = "realisticseasons";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ConfigManager.load();
		ModSounds.register();
		ModParticles.register();
		ModBlocks.register();
		ModItems.register();
		ModNetworking.registerPayloads();

		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> SeasonsCommand.register(dispatcher));
		ServerTickEvents.END_SERVER_TICK.register(SeasonManager::tick);
		ServerLifecycleEvents.SERVER_STARTED.register(SeasonManager::start);
		ServerLifecycleEvents.SERVER_STOPPED.register(SeasonManager::stop);
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> SeasonManager.sync(handler.player));
		ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> AnimalBehaviour.attach(entity));
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
			if (!alive) {
				PlayerClimate.reset(newPlayer);
			}
		});
	}
}
