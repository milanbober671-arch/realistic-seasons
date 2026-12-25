package pl.realisticseasons.client.hud;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import pl.realisticseasons.RealisticSeasons;
import pl.realisticseasons.client.ClientConfig;
import pl.realisticseasons.client.ClientSeasonData;
import pl.realisticseasons.core.ColorModel;
import pl.realisticseasons.core.Season;
import pl.realisticseasons.network.PlayerClimatePayload;
import pl.realisticseasons.network.SeasonSyncPayload;

public class SeasonHud implements HudElement {
	private static final Identifier SEASON_ICONS = RealisticSeasons.id("textures/gui/season_icons.png");
	private static final Identifier LINE_ICONS = RealisticSeasons.id("textures/gui/hud_icons.png");
	/** Spring, summer, autumn, winter. */
	private static final int[] ACCENT = {0x7ED957, 0xFFC83D, 0xE8792B, 0x8FD3FF};
	private static final int CHANGE_TICKS = 120;

	private static Season shown;
	private static Season previous;
	private static int changeTicks;

	public static void reset() {
		shown = null;
		previous = null;
		changeTicks = 0;
	}

	public static void tick() {
		Season now = ClientSeasonData.currentSeason();
		if (now != null && now != shown) {
			previous = shown;
			changeTicks = shown == null ? 0 : CHANGE_TICKS;
			shown = now;
		} else if (changeTicks > 0) {
			changeTicks--;
		}
	}

	@Override
	public void render(DrawContext context, RenderTickCounter tickCounter) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.options.hudHidden || client.currentScreen instanceof HudConfigScreen) {
			return;
		}
		ClientConfig config = ClientConfig.get();
		if (config.temperatureOverlay) {
			overlay(context);
		}
		if (!config.hudEnabled || client.inGameHud.getDebugHud().shouldShowDebugHud()
				|| ClientSeasonData.season() == null) {
			return;
		}
		int[] size = size();
		float scale = config.hudScale;
		float x = config.hudX * Math.max(0, context.getScaledWindowWidth() - size[0] * scale);
		float y = config.hudY * Math.max(0, context.getScaledWindowHeight() - size[1] * scale);
		if (changeTicks > CHANGE_TICKS - 15) {
			// The panel slides in when a new season starts.
			x -= (changeTicks - (CHANGE_TICKS - 15)) / 15f * (size[0] * scale + 10);
		}
		draw(context, x, y, scale);
		banner(context);
	}

	private static List<Text> lines() {
		List<Text> lines = new ArrayList<>();
		SeasonSyncPayload s = ClientSeasonData.season();
		PlayerClimatePayload c = ClientSeasonData.climate();
		Season season = ClientSeasonData.currentSeason();
		if (s == null || season == null) {
			lines.add(Text.translatable("hud.realisticseasons.no_data"));
			return lines;
		}
		long seconds = s.ticksRemaining() / 20;
		lines.add(Text.translatable("hud.realisticseasons.day", s.day(), s.length()));
		lines.add(Text.translatable("hud.realisticseasons.next",
				Text.translatable("season.realisticseasons." + season.next().key())));
		lines.add(Text.translatable("hud.realisticseasons.change_in", s.length() - s.day(),
				String.format(Locale.ROOT, "%d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60)));
		if (c != null) {
			lines.add(Text.translatable("hud.realisticseasons.temperature", Math.round(c.ambient())));
			lines.add(Text.translatable("hud.realisticseasons.weather",
					Text.translatable("weather.realisticseasons." + ClientSeasonData.localWeather().key())));
			lines.add(Text.translatable("hud.realisticseasons.body", String.format(Locale.ROOT, "%.1f", c.body())));
		}
		return lines;
	}

	/** Unscaled width and height of the panel. */
	public static int[] size() {
		TextRenderer font = MinecraftClient.getInstance().textRenderer;
		List<Text> lines = lines();
		int width = 130;
		for (Text line : lines) {
			width = Math.max(width, font.getWidth(line) + 24);
		}
		return new int[] {width, 28 + lines.size() * 11};
	}

	public static void draw(DrawContext context, float x, float y, float scale) {
		TextRenderer font = MinecraftClient.getInstance().textRenderer;
		Season season = shown == null ? Season.SPRING : shown;
		int accent = ACCENT[season.ordinal()];
		if (changeTicks > 0 && previous != null) {
			accent = ColorModel.mix(ACCENT[previous.ordinal()], accent, (CHANGE_TICKS - changeTicks) / 60f);
		}
		List<Text> lines = lines();
		int[] size = size();

		context.getMatrices().pushMatrix();
		context.getMatrices().translate(x, y);
		context.getMatrices().scale(scale, scale);
		context.fill(0, 0, size[0], size[1], 0xA0101418);
		context.fill(0, 0, 2, size[1], 0xFF000000 | accent);
		context.drawTexture(RenderPipelines.GUI_TEXTURED, SEASON_ICONS, 6, 3, season.ordinal() * 16, 0, 16, 16, 64, 16);
		context.drawTextWithShadow(font, Text.translatable("season.realisticseasons." + season.key())
				.formatted(Formatting.BOLD), 26, 7, 0xFF000000 | accent);
		for (int i = 0; i < lines.size(); i++) {
			int top = 22 + i * 11;
			context.drawTexture(RenderPipelines.GUI_TEXTURED, LINE_ICONS, 7, top, i * 8, 0, 8, 8, 48, 8);
			context.drawTextWithShadow(font, lines.get(i), 19, top, 0xFFE8E8E8);
		}
		SeasonSyncPayload s = ClientSeasonData.season();
		if (s != null) {
			context.fill(6, size[1] - 4, size[0] - 4, size[1] - 2, 0x60FFFFFF);
			context.fill(6, size[1] - 4, 6 + Math.round((size[0] - 10) * s.progress()), size[1] - 2, 0xFF000000 | accent);
		}
		context.getMatrices().popMatrix();
	}

	private static void banner(DrawContext context) {
		if (changeTicks <= 0 || shown == null) {
			return;
		}
		float alpha = Math.min(1, Math.min(changeTicks / 30f, (CHANGE_TICKS - changeTicks) / 20f));
		int a = (int) (alpha * 255);
		if (a < 8) {
			return;
		}
		context.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer,
				Text.translatable("message.realisticseasons.season_started",
						Text.translatable("season.realisticseasons." + shown.key())),
				context.getScaledWindowWidth() / 2, context.getScaledWindowHeight() / 4,
				a << 24 | ACCENT[shown.ordinal()]);
	}

	/** Frost creeping in from the edges when chilled, an orange haze when overheated. */
	private static void overlay(DrawContext context) {
		PlayerClimatePayload c = ClientSeasonData.climate();
		if (c == null) {
			return;
		}
		float cold = Math.max(0, Math.min(1, (35.8f - c.body()) / 3));
		float heat = Math.max(0, Math.min(1, (c.body() - 38.2f) / 2.5f));
		float strength = Math.max(cold, heat);
		if (strength <= 0) {
			return;
		}
		int rgb = cold > heat ? 0xCFEBFF : 0xFF8A2A;
		int edge = (int) (strength * 120) << 24 | rgb;
		int width = context.getScaledWindowWidth();
		int height = context.getScaledWindowHeight();
		int band = height / 4;
		context.fillGradient(0, 0, width, band, edge, rgb);
		context.fillGradient(0, height - band, width, height, rgb, edge);
		for (int i = 0; i < 6; i++) {
			int colour = (int) (strength * 90 * (6 - i) / 6) << 24 | rgb;
			context.fill(i * 6, 0, i * 6 + 6, height, colour);
			context.fill(width - i * 6 - 6, 0, width - i * 6, height, colour);
		}
	}
}
