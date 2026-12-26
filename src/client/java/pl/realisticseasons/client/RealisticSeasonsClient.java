package pl.realisticseasons.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.BlockRenderLayer;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import pl.realisticseasons.RealisticSeasons;
import pl.realisticseasons.client.effect.AmbientEffects;
import pl.realisticseasons.client.effect.AmbientSounds;
import pl.realisticseasons.client.effect.Footprints;
import pl.realisticseasons.client.hud.HudConfigScreen;
import pl.realisticseasons.client.hud.SeasonLengthScreen;
import pl.realisticseasons.client.hud.SeasonHud;
import pl.realisticseasons.client.particle.ButterflyParticle;
import pl.realisticseasons.client.particle.FallingLeafParticle;
import pl.realisticseasons.client.particle.FootprintParticle;
import pl.realisticseasons.client.particle.WeatherParticle;
import pl.realisticseasons.network.PlayerClimatePayload;
import pl.realisticseasons.network.SeasonSyncPayload;
import pl.realisticseasons.registry.ModBlocks;
import pl.realisticseasons.registry.ModParticles;

public class RealisticSeasonsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientConfig.load();

		ClientPlayNetworking.registerGlobalReceiver(SeasonSyncPayload.ID, (payload, context) ->
				ClientSeasonData.accept(payload, context.client()));
		ClientPlayNetworking.registerGlobalReceiver(PlayerClimatePayload.ID, (payload, context) ->
				ClientSeasonData.accept(payload));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			ClientSeasonData.reset(client);
			SeasonHud.reset();
			AmbientSounds.reset();
			Footprints.reset();
		});

		HudElementRegistry.addLast(RealisticSeasons.id("season_hud"), new SeasonHud());

		KeyBinding.Category category = KeyBinding.Category.create(RealisticSeasons.id("general"));
		KeyBinding toggle = KeyBindingHelper.registerKeyBinding(
				new KeyBinding("key.realisticseasons.toggle_hud", GLFW.GLFW_KEY_H, category));
		KeyBinding settings = KeyBindingHelper.registerKeyBinding(
				new KeyBinding("key.realisticseasons.hud_settings", GLFW.GLFW_KEY_J, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (toggle.wasPressed()) {
				ClientConfig.get().hudEnabled = !ClientConfig.get().hudEnabled;
				ClientConfig.save();
			}
			while (settings.wasPressed()) {
				client.setScreen(new HudConfigScreen());
			}
			if (client.world != null && client.player != null && !client.isPaused()) {
				SeasonHud.tick();
				AmbientEffects.tick(client);
				AmbientSounds.tick(client);
				Footprints.tick(client);
			}
		});

		// A button in the pause menu, for those who do not use the keys.
		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (screen instanceof GameMenuScreen && client.world != null) {
				Screens.getButtons(screen).add(ButtonWidget.builder(Text.translatable("screen.realisticseasons.open"),
						button -> client.setScreen(new SeasonLengthScreen(screen))).dimensions(4, 4, 100, 20).build());
			}
		});

		for (var flower : ModBlocks.FLOWERS) {
			BlockRenderLayerMap.putBlock(flower, BlockRenderLayer.CUTOUT);
		}
		BlockRenderLayerMap.putBlock(ModBlocks.FALLEN_LEAVES, BlockRenderLayer.CUTOUT);
		BlockRenderLayerMap.putBlock(ModBlocks.ICE_GLAZE, BlockRenderLayer.TRANSLUCENT);
		BlockRenderLayerMap.putBlock(ModBlocks.PUDDLE, BlockRenderLayer.TRANSLUCENT);

		// Birch leaves use a fixed colour instead of the biome foliage colour.
		ColorProviderRegistry.BLOCK.register((state, world, pos, tintIndex) -> SeasonColors.foliage(0xFF80A755, pos),
				Blocks.BIRCH_LEAVES);

		ParticleFactoryRegistry particles = ParticleFactoryRegistry.getInstance();
		particles.register(ModParticles.FALLING_LEAF, sprites -> (type, world, x, y, z, vx, vy, vz, random) ->
				new FallingLeafParticle(world, x, y, z, vx, vy, vz, sprites.getSprite(random)));
		particles.register(ModParticles.SNOW_GUST, sprites -> (type, world, x, y, z, vx, vy, vz, random) ->
				new WeatherParticle(world, x, y, z, vx, vy, vz, sprites.getSprite(random), WeatherParticle.Kind.SNOW));
		particles.register(ModParticles.HAIL, sprites -> (type, world, x, y, z, vx, vy, vz, random) ->
				new WeatherParticle(world, x, y, z, vx, vy, vz, sprites.getSprite(random), WeatherParticle.Kind.HAIL));
		particles.register(ModParticles.HEAT_HAZE, sprites -> (type, world, x, y, z, vx, vy, vz, random) ->
				new WeatherParticle(world, x, y, z, vx, vy, vz, sprites.getSprite(random), WeatherParticle.Kind.HAZE));
		particles.register(ModParticles.BUTTERFLY, sprites -> (type, world, x, y, z, vx, vy, vz, random) ->
				new ButterflyParticle(world, x, y, z, sprites, random.nextInt(3)));
		particles.register(ModParticles.FOOTPRINT, sprites -> (type, world, x, y, z, vx, vy, vz, random) ->
				new FootprintParticle(world, x, y, z, (float) vx, sprites.getSprite(random)));
	}
}
