package pl.realisticseasons.client.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import pl.realisticseasons.client.ClientSeasonData;
import pl.realisticseasons.core.Season;
import pl.realisticseasons.network.SeasonSyncPayload;

/** How many game days each season lasts. Saving sends the commands to the server. */
public class SeasonLengthScreen extends Screen {
	private final Screen parent;
	/** Edited values; null until the server has sent the current ones. */
	private int[] days;

	public SeasonLengthScreen(Screen parent) {
		super(Text.translatable("screen.realisticseasons.lengths"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		SeasonSyncPayload sync = ClientSeasonData.season();
		if (days == null && sync != null) {
			days = sync.lengths().clone();
		}
		int centre = width / 2;
		if (days != null) {
			for (int i = 0; i < 4; i++) {
				int y = rowY(i);
				step(centre - 130, y, i, -10);
				step(centre - 88, y, i, -1);
				step(centre + 48, y, i, 1);
				step(centre + 90, y, i, 10);
			}
			addDrawableChild(ButtonWidget.builder(Text.translatable("screen.realisticseasons.save"), b -> save())
					.dimensions(centre - 130, rowY(4) + 8, 84, 20).build());
			addDrawableChild(ButtonWidget.builder(Text.translatable("screen.realisticseasons.defaults"), b -> {
				days = new int[] {30, 30, 30, 30};
			}).dimensions(centre - 42, rowY(4) + 8, 84, 20).build());
		}
		addDrawableChild(ButtonWidget.builder(Text.translatable("screen.realisticseasons.back"), b -> close())
				.dimensions(centre + 46, rowY(4) + 8, 84, 20).build());
	}

	private int rowY(int row) {
		return Math.max(44, height / 2 - 64) + row * 24;
	}

	private void step(int x, int y, int season, int change) {
		String label = change > 0 ? "+" + change : Integer.toString(change);
		addDrawableChild(ButtonWidget.builder(Text.literal(label),
				b -> days[season] = Math.max(1, Math.min(1000, days[season] + change)))
				.dimensions(x, y, 40, 20).build());
	}

	private void save() {
		SeasonSyncPayload sync = ClientSeasonData.season();
		if (sync == null || client.player == null) {
			return;
		}
		for (Season season : Season.values()) {
			int value = days[season.ordinal()];
			if (value != sync.lengths()[season.ordinal()]) {
				client.player.networkHandler.sendChatCommand("seasons length " + season.key() + " " + value);
			}
		}
		// Back to the game, so the server is not paused while it applies the change.
		client.setScreen(null);
	}

	@Override
	public void tick() {
		if (days == null && ClientSeasonData.season() != null) {
			clearAndInit();
		}
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		context.drawCenteredTextWithShadow(textRenderer, title, width / 2, rowY(0) - 30, 0xFFFFFFFF);
		context.drawCenteredTextWithShadow(textRenderer, Text.translatable(days == null
				? "hud.realisticseasons.no_data" : "screen.realisticseasons.day_note"),
				width / 2, rowY(0) - 16, 0xFFAAAAAA);
		if (days == null) {
			return;
		}
		for (Season season : Season.values()) {
			int i = season.ordinal();
			context.drawCenteredTextWithShadow(textRenderer, Text.translatable("screen.realisticseasons.season_days",
					Text.translatable("season.realisticseasons." + season.key()), days[i]),
					width / 2, rowY(i) + 6, 0xFFFFFFFF);
		}
	}

	@Override
	public void close() {
		client.setScreen(parent);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
