package pl.realisticseasons.client.hud;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import pl.realisticseasons.client.ClientConfig;
import pl.realisticseasons.client.ClientSeasonData;
import pl.realisticseasons.client.SeasonColors;

/** Drag the panel to move it, scroll to resize it, and toggle visual effects. */
public class HudConfigScreen extends Screen {
	private boolean dragging;
	private float panelX;
	private float panelY;
	private int lastMouseX;
	private int lastMouseY;
	private float grabX;
	private float grabY;

	public HudConfigScreen() {
		super(Text.translatable("screen.realisticseasons.title"));
	}

	@Override
	protected void init() {
		ClientConfig config = ClientConfig.get();
		addDrawableChild(ButtonWidget.builder(Text.translatable("screen.realisticseasons.lengths"), b -> {
			ClientConfig.save();
			client.setScreen(new SeasonLengthScreen(this));
		}).dimensions(width / 2 - 100, 8, 200, 20).build());
		int x = width / 2 - 155;
		int y = height - 76;
		button(x, y, "hud", onOff(config.hudEnabled), () -> config.hudEnabled = !config.hudEnabled);
		button(x + 105, y, "quality", Text.literal(Integer.toString(config.effectQuality)),
				() -> config.effectQuality = (config.effectQuality + 1) % 4);
		button(x + 210, y, "sounds", onOff(config.ambientSounds), () -> config.ambientSounds = !config.ambientSounds);
		button(x, y + 24, "colors", onOff(config.seasonalColors), () -> {
			config.seasonalColors = !config.seasonalColors;
			SeasonColors.refresh(client);
		});
		button(x + 105, y + 24, "fog", onOff(config.weatherFog), () -> config.weatherFog = !config.weatherFog);
		button(x + 210, y + 24, "footprints", onOff(config.footprints), () -> config.footprints = !config.footprints);
		button(x, y + 48, "smaller", Text.empty(), () -> config.hudScale -= 0.1f);
		button(x + 105, y + 48, "bigger", Text.empty(), () -> config.hudScale += 0.1f);
		addDrawableChild(ButtonWidget.builder(Text.translatable("screen.realisticseasons.done"), b -> close())
				.dimensions(x + 210, y + 48, 100, 20).build());
	}

	private static Text onOff(boolean value) {
		return Text.translatable(value ? "screen.realisticseasons.on" : "screen.realisticseasons.off");
	}

	private void button(int x, int y, String key, Text value, Runnable action) {
		addDrawableChild(ButtonWidget.builder(Text.translatable("screen.realisticseasons." + key, value), b -> {
			action.run();
			ClientConfig.get().sanitize();
			clearAndInit();
		}).dimensions(x, y, 100, 20).build());
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		lastMouseX = mouseX;
		lastMouseY = mouseY;
		ClientConfig config = ClientConfig.get();
		int[] size = SeasonHud.size();
		float freeX = Math.max(1, width - size[0] * config.hudScale);
		float freeY = Math.max(1, height - size[1] * config.hudScale);
		if (dragging) {
			config.hudX = (mouseX - grabX) / freeX;
			config.hudY = (mouseY - grabY) / freeY;
			config.sanitize();
		}
		panelX = config.hudX * freeX;
		panelY = config.hudY * freeY;
		SeasonHud.draw(context, panelX, panelY, config.hudScale);
		context.drawCenteredTextWithShadow(textRenderer, Text.translatable(ClientSeasonData.season() == null
				? "hud.realisticseasons.no_data" : "screen.realisticseasons.help"), width / 2, height - 90, 0xFFFFFFFF);
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (super.mouseClicked(click, doubled)) {
			return true;
		}
		float scale = ClientConfig.get().hudScale;
		int[] size = SeasonHud.size();
		if (lastMouseX >= panelX && lastMouseX <= panelX + size[0] * scale && lastMouseY >= panelY
				&& lastMouseY <= panelY + size[1] * scale) {
			dragging = true;
			grabX = lastMouseX - panelX;
			grabY = lastMouseY - panelY;
			return true;
		}
		return false;
	}

	@Override
	public boolean mouseReleased(Click click) {
		dragging = false;
		return super.mouseReleased(click);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		ClientConfig.get().hudScale += (float) Math.signum(vertical) * 0.1f;
		ClientConfig.get().sanitize();
		return true;
	}

	@Override
	public void close() {
		ClientConfig.save();
		super.close();
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
