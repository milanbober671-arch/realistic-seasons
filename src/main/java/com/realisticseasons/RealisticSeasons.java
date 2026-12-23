package com.realisticseasons;

import com.realisticseasons.block.ModBlocks;
import com.realisticseasons.net.SeasonSyncPayload;
import com.realisticseasons.world.BlizzardHandler;
import com.realisticseasons.world.WeatherController;
import com.realisticseasons.world.WorldEffects;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RealisticSeasons implements ModInitializer {
    public static final String MOD_ID = "realisticseasons";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        SeasonConfig.load();
        ModBlocks.register();
        PayloadTypeRegistry.playS2C().register(SeasonSyncPayload.TYPE, SeasonSyncPayload.CODEC);

        ServerLifecycleEvents.SERVER_STARTED.register(SeasonManager::start);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> SeasonManager.sync(handler.getPlayer()));
        CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) ->
                SeasonCommand.register(dispatcher));

        ServerTickEvents.END_WORLD_TICK.register(level -> {
            if (level.dimension() != Level.OVERWORLD) return;
            SeasonManager.tick(level);
            WeatherController.tick(level);
            WorldEffects.tick(level);
            BlizzardHandler.tick(level);
        });

        // No bone meal on crops in winter.
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (SeasonConfig.is("cropEffects") && SeasonState.season() == Season.WINTER
                    && level.dimension() == Level.OVERWORLD
                    && player.getItemInHand(hand).is(Items.BONE_MEAL)
                    && Crops.isCrop(level.getBlockState(hit.getBlockPos()))) {
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });
    }
}
