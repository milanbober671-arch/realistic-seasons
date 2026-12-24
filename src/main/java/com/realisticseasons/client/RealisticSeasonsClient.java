package com.realisticseasons.client;

import com.realisticseasons.RealisticSeasons;
import com.realisticseasons.Season;
import com.realisticseasons.SeasonConfig;
import com.realisticseasons.SeasonState;
import com.realisticseasons.net.SeasonSyncPayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.block.Blocks;

public class RealisticSeasonsClient implements ClientModInitializer {
    private static Season shownSeason;
    private static int shownDay;

    private static void registerHud() {
        HudSettings.load();
        KeyMapping.Category category = KeyMapping.Category.register(RealisticSeasons.id("keys"));
        KeyMapping toggle = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.realisticseasons.toggle_hud", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, category));
        KeyMapping settings = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.realisticseasons.hud_settings", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.consumeClick()) {
                HudSettings.enabled = !HudSettings.enabled;
                HudSettings.save();
            }
            while (settings.consumeClick()) client.setScreen(new HudScreen());
        });
        HudElementRegistry.addLast(RealisticSeasons.id("season_hud"), (graphics, delta) -> {
            Minecraft client = Minecraft.getInstance();
            // Hidden with F1, under F3, and while the settings screen draws its own preview.
            if (HudSettings.enabled && !client.options.hideGui && !client.getDebugOverlay().showDebugScreen()
                    && !(client.screen instanceof HudScreen)) {
                SeasonHud.render(graphics);
            }
        });
    }

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(SeasonSyncPayload.TYPE, (payload, context) ->
                context.client().execute(() -> {
                    Season season = Season.byOrdinal(payload.season());
                    SeasonState.set(season, payload.day(), payload.length());
                    SeasonHud.accept(payload);
                    // Rebuild chunk meshes so the new colours appear.
                    if (season != shownSeason || payload.day() != shownDay) {
                        shownSeason = season;
                        shownDay = payload.day();
                        if (context.client().level != null) context.client().levelRenderer.allChanged();
                    }
                }));

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            SeasonState.set(Season.SPRING, 1, Season.DEFAULT_DAYS);
            SeasonHud.data = null;
            shownSeason = null;
            Atmosphere.blizzard = 0;
        });

        ClientTickEvents.END_CLIENT_TICK.register(ClientEffects::tick);
        registerHud();

        // Oak-like trees use the biome colour.
        ColorProviderRegistry.BLOCK.register((state, view, pos, tintIndex) -> {
            if (view == null || pos == null) return SeasonColors.foliage(FoliageColor.FOLIAGE_DEFAULT);
            int base = BiomeColors.getAverageFoliageColor(view, pos);
            if (SeasonState.season() == Season.AUTUMN) {
                return 0xFF000000 | SeasonColors.autumnLeaves(base, pos.getX(), pos.getZ());
            }
            return 0xFF000000 | base;
        }, Blocks.OAK_LEAVES, Blocks.JUNGLE_LEAVES, Blocks.ACACIA_LEAVES, Blocks.DARK_OAK_LEAVES,
                Blocks.MANGROVE_LEAVES);

        // Birch and spruce have fixed vanilla colours.
        ColorProviderRegistry.BLOCK.register((state, view, pos, tintIndex) -> {
            Season season = SeasonState.season();
            if (season == Season.AUTUMN && pos != null) {
                return 0xFF000000 | SeasonColors.autumnLeaves(FoliageColor.FOLIAGE_BIRCH, pos.getX(), pos.getZ());
            }
            return 0xFF000000 | SeasonColors.foliage(FoliageColor.FOLIAGE_BIRCH);
        }, Blocks.BIRCH_LEAVES);

        ColorProviderRegistry.BLOCK.register((state, view, pos, tintIndex) ->
                0xFF000000 | (SeasonState.season() == Season.WINTER
                        ? SeasonColors.foliage(FoliageColor.FOLIAGE_EVERGREEN)
                        : FoliageColor.FOLIAGE_EVERGREEN), Blocks.SPRUCE_LEAVES);

        HudElementRegistry.addFirst(RealisticSeasons.id("season_overlay"), (graphics, delta) -> {
            if (!SeasonConfig.is("screenOverlay")) return;
            int color = 0;
            float storm = Atmosphere.blizzard;
            if (storm > 0.05F) {
                color = ((int) (70 * storm) << 24) | 0xE8EEF5;
            } else if (SeasonState.season() == Season.SUMMER && SeasonConfig.is("heatEffect")) {
                color = 0x0AFFB040;
            } else if (SeasonState.season() == Season.AUTUMN) {
                color = 0x0AA05A20;
            }
            if (color != 0) graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), color);
        });
    }
}
