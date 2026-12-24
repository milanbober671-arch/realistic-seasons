package com.realisticseasons.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** HUD settings: drag the panel to move it, buttons for the rest. */
final class HudScreen extends Screen {
    private boolean dragging;
    private double grabX;
    private double grabY;

    HudScreen() {
        super(Component.translatable("screen.realisticseasons.hud"));
    }

    @Override
    protected void init() {
        int x = width / 2 - 75;
        int y = height / 2 - 16;
        addRenderableWidget(Button.builder(toggle("enabled", HudSettings.enabled), b -> {
            HudSettings.enabled = !HudSettings.enabled;
            b.setMessage(toggle("enabled", HudSettings.enabled));
        }).bounds(x, y, 150, 20).build());
        addRenderableWidget(Button.builder(toggle("animations", HudSettings.animations), b -> {
            HudSettings.animations = !HudSettings.animations;
            b.setMessage(toggle("animations", HudSettings.animations));
        }).bounds(x, y + 24, 150, 20).build());
        addRenderableWidget(Button.builder(Component.literal("-"),
                b -> HudSettings.setScale(HudSettings.scale - 0.1F)).bounds(x, y + 48, 30, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"),
                b -> HudSettings.setScale(HudSettings.scale + 0.1F)).bounds(x + 120, y + 48, 30, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(x, y + 72, 150, 20).build());
    }

    private static Component toggle(String key, boolean on) {
        return Component.translatable("screen.realisticseasons." + key,
                Component.translatable(on ? "options.on" : "options.off"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 44, 0xFFFFFFFF);
        graphics.drawCenteredString(font, Component.translatable("screen.realisticseasons.drag"),
                width / 2, height / 2 - 32, 0xFFAAAAAA);
        graphics.drawCenteredString(font, Component.translatable("screen.realisticseasons.scale",
                Math.round(HudSettings.scale * 100)), width / 2, height / 2 + 38, 0xFFFFFFFF);
        SeasonHud.render(graphics);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;
        double dx = event.x() - SeasonHud.left(width, font);
        double dy = event.y() - SeasonHud.top(height);
        if (dx >= 0 && dy >= 0 && dx < SeasonHud.width(font) * HudSettings.scale
                && dy < SeasonHud.height() * HudSettings.scale) {
            dragging = true;
            grabX = dx;
            grabY = dy;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        if (!dragging) return super.mouseDragged(event, deltaX, deltaY);
        float freeX = width - 8 - SeasonHud.width(font) * HudSettings.scale;
        float freeY = height - 8 - SeasonHud.height() * HudSettings.scale;
        HudSettings.move(freeX <= 0 ? 0 : (float) (event.x() - grabX - 4) / freeX,
                freeY <= 0 ? 0 : (float) (event.y() - grabY - 4) / freeY);
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = false;
        return super.mouseReleased(event);
    }

    @Override
    public void removed() {
        HudSettings.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
