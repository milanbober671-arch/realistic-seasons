package com.realisticseasons.client;

import com.realisticseasons.Countdown;
import com.realisticseasons.Season;
import com.realisticseasons.Weather;
import com.realisticseasons.net.SeasonSyncPayload;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

/** The season panel. All numbers come from the server's last packet. */
final class SeasonHud {
    private static final Identifier ICONS = com.realisticseasons.RealisticSeasons.id("textures/gui/hud_icons.png");
    private static final int ICON = 9;
    private static final int ICONS_WIDTH = 126;
    private static final int[] ACCENT = {0x7FD857, 0xFFC93C, 0xE8802A, 0x8FD3FF};
    private static final int MARGIN = 4;

    static SeasonSyncPayload data;
    private static long changedAt;

    private SeasonHud() {}

    static void accept(SeasonSyncPayload payload) {
        if (data != null && data.season() != payload.season()) changedAt = Util.getMillis();
        data = payload;
    }

    private record Row(int icon, Component text) {}

    private static List<Row> rows(SeasonSyncPayload d) {
        Season season = Season.byOrdinal(d.season());
        Weather weather = Weather.byOrdinal(d.weather());
        List<Row> rows = new ArrayList<>();
        rows.add(new Row(season.ordinal(), Component.translatable("hud.realisticseasons." + season.id)));
        rows.add(new Row(4, Component.translatable("hud.realisticseasons.day", d.day(), d.length())));
        rows.add(new Row(season.next().ordinal(), Component.translatable("hud.realisticseasons.next",
                Component.translatable("hud.realisticseasons." + season.next().id))));
        rows.add(new Row(5, d.advancing()
                ? Component.translatable("hud.realisticseasons.left", d.ticksLeft() / Season.DAY_TICKS,
                        Countdown.gameClock(d.ticksLeft()))
                : Component.translatable("hud.realisticseasons.paused")));
        if (d.advancing()) {
            rows.add(new Row(-1, Component.translatable("hud.realisticseasons.real", Countdown.clock(d.realTicksLeft()))));
        }
        rows.add(new Row(6, Component.translatable("hud.realisticseasons.temperature", d.temperature())));
        // Weather icons start at index 7 in the strip.
        rows.add(new Row(weather == Weather.NONE ? -1 : 7 + weather.ordinal(),
                Component.translatable("hud.realisticseasons.weather",
                        Component.translatable(weather.translationKey()))));
        return rows;
    }

    static int width(Font font) {
        int width = 90;
        if (data != null) {
            for (Row row : rows(data)) width = Math.max(width, font.width(row.text) + ICON + 14);
        }
        return width;
    }

    static int height() {
        return data == null ? 0 : rows(data).size() * 11 + 11;
    }

    static int left(int screenWidth, Font font) {
        return MARGIN + Math.round(Math.max(0, screenWidth - 2 * MARGIN - width(font) * HudSettings.scale) * HudSettings.x);
    }

    static int top(int screenHeight) {
        return MARGIN + Math.round(Math.max(0, screenHeight - 2 * MARGIN - height() * HudSettings.scale) * HudSettings.y);
    }

    static void render(GuiGraphics graphics) {
        Minecraft client = Minecraft.getInstance();
        SeasonSyncPayload d = data;
        if (d == null) return;
        Font font = client.font;
        int width = width(font);
        int height = height();
        int accent = ACCENT[Math.floorMod(d.season(), ACCENT.length)];
        long now = Util.getMillis();
        boolean animate = HudSettings.animations;
        // After a season change the panel slides in again.
        float intro = animate ? Math.min(1.0F, (now - changedAt) / 800.0F) : 1.0F;
        float slide = (1 - intro) * (1 - intro) * (HudSettings.x < 0.5F ? -1 : 1) * width;

        graphics.pose().pushMatrix();
        graphics.pose().translate(left(graphics.guiWidth(), font) + slide, top(graphics.guiHeight()));
        graphics.pose().scale(HudSettings.scale, HudSettings.scale);

        graphics.fill(0, 0, width, height, 0xA0101014);
        graphics.fill(0, 0, width, 13, 0x50000000 | accent);
        graphics.fill(0, 0, 2, height, 0xFF000000 | accent);

        List<Row> rows = rows(d);
        int rowY = 3;
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            if (row.icon >= 0) {
                float bob = animate && i == 0 ? (float) Math.sin(now / 350.0) : 0;
                graphics.pose().pushMatrix();
                graphics.pose().translate(5, rowY - 1 + bob);
                graphics.blit(RenderPipelines.GUI_TEXTURED, ICONS, 0, 0, row.icon * ICON, 0,
                        ICON, ICON, ICONS_WIDTH, ICON);
                graphics.pose().popMatrix();
            }
            int color = i == 0 ? 0xFF000000 | accent : 0xFFF0F0F0;
            // The countdown pulses during the last day of a season.
            if (animate && row.icon == 5 && d.advancing() && d.ticksLeft() < Season.DAY_TICKS && now / 500 % 2 == 0) {
                color = 0xFF000000 | accent;
            }
            graphics.drawString(font, row.text, ICON + 9, rowY, color, true);
            rowY += i == 0 ? 13 : 11;
        }

        // Progress through the season.
        float done = 1.0F - d.ticksLeft() / (float) (d.length() * Season.DAY_TICKS);
        int bar = width - 10;
        int filled = Math.round(bar * Math.max(0, Math.min(1, done)));
        graphics.fill(5, height - 5, 5 + bar, height - 3, 0x60FFFFFF);
        graphics.fill(5, height - 5, 5 + filled, height - 3, 0xFF000000 | accent);
        if (animate && filled > 6) {
            int shine = (int) (now / 30 % (filled - 4));
            graphics.fill(5 + shine, height - 5, 9 + shine, height - 3, 0x90FFFFFF);
        }
        graphics.pose().popMatrix();
    }
}
