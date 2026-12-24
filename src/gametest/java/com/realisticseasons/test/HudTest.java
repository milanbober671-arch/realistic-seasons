package com.realisticseasons.test;

import com.realisticseasons.Season;
import com.realisticseasons.SeasonData;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.world.TestWorldSave;

@SuppressWarnings("UnstableApiUsage")
public class HudTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        context.runOnClient(client -> {
            client.getLanguageManager().setSelected("pl_pl");
            client.options.languageCode = "pl_pl";
            client.reloadResourcePacks();
        });
        context.waitTicks(200);

        TestWorldSave save;
        long left;
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            save = world.getWorldSave();
            world.getClientWorld().waitForChunksRender();
            context.waitTicks(40);
            // The countdown must run once time does.
            world.getServer().runCommand("gamerule advance_time true");
            long before = world.getServer().computeOnServer(server -> SeasonData.get(server).ticksLeft());
            context.waitTicks(100);
            long after = world.getServer().computeOnServer(server -> SeasonData.get(server).ticksLeft());
            if (after >= before) throw new AssertionError("Countdown stands still: " + before + " -> " + after);
            context.takeScreenshot("1-spring");
            for (Season season : new Season[] {Season.SUMMER, Season.AUTUMN, Season.WINTER}) {
                world.getServer().runCommand("season set " + season.id);
                context.waitTicks(100);
                context.takeScreenshot("2-" + season.id);
            }
            world.getServer().runCommand("season set autumn");
            context.waitTicks(100);
            context.runOnClient(client -> client.player.connection.sendCommand("seasons info"));
            context.waitTicks(20);
            context.takeScreenshot("3-info-command");
            context.getInput().pressKey(org.lwjgl.glfw.GLFW.GLFW_KEY_J);
            context.waitTicks(20);
            context.takeScreenshot("4-hud-settings");
            context.setScreen(() -> null);
            left = world.getServer().computeOnServer(server -> SeasonData.get(server).ticksLeft());
        }

        // Leaving and re-entering the world must not reset the countdown.
        try (TestSingleplayerContext world = save.open()) {
            world.getClientWorld().waitForChunksRender();
            world.getServer().runOnServer(server -> {
                SeasonData data = SeasonData.get(server);
                if (data.season() != Season.AUTUMN || data.ticksLeft() > left) {
                    throw new AssertionError("Season reset after reload: " + data.season() + " " + data.ticksLeft());
                }
            });
            context.waitTicks(40);
            context.takeScreenshot("5-after-reload");
        }
    }
}
