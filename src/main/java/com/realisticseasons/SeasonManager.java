package com.realisticseasons;

import com.realisticseasons.net.SeasonSyncPayload;
import com.realisticseasons.world.WeatherController;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.gamerules.GameRules;

public final class SeasonManager {
    private static long lastDayTime = -1;
    private static long serverTicks;

    private SeasonManager() {}

    public static void start(MinecraftServer server) {
        lastDayTime = -1;
        SeasonData data = SeasonData.get(server);
        SeasonState.set(data.season(), data.day());
    }

    public static void tick(ServerLevel level) {
        MinecraftServer server = level.getServer();
        SeasonData data = SeasonData.get(server);
        serverTicks++;

        long now = level.getDayTime();

        if (SeasonConfig.is("summerLongDays") && data.season() == Season.SUMMER
                && level.getGameRules().get(GameRules.ADVANCE_TIME)) {
            long timeOfDay = Math.floorMod(now, Season.DAY_TICKS);
            if (timeOfDay < 12000 && serverTicks % 5 == 0) {
                level.setDayTime(now - 1);       // day lasts 25% longer
            } else if (timeOfDay >= 12000 && serverTicks % 4 == 0) {
                level.setDayTime(now + 1);       // night is 20% shorter
            }
        }
        long after = level.getDayTime();
        if (lastDayTime >= 0) {
            // Counts world time, so longer summer days do not stretch the season.
            // Sleeping jumps forward and counts; turning the clock back does not.
            long delta = after - lastDayTime;
            if (delta > 0) data.addTicks(Math.min(delta, Season.DAY_TICKS));
        }
        lastDayTime = after;

        if (data.ticks() >= Season.LENGTH) {
            change(server, data.season().next());
        } else if (data.day() != SeasonState.day() || data.season() != SeasonState.season()) {
            SeasonState.set(data.season(), data.day());
            syncAll(server);
        }
    }

    public static void change(MinecraftServer server, Season season) {
        SeasonData data = SeasonData.get(server);
        data.setSeason(season);
        SeasonState.set(season, 1);
        syncAll(server);
        WeatherController.roll(server.overworld());

        Component title = Component.translatable(season.translationKey());
        Component subtitle = Component.translatable("message.realisticseasons.started." + season.id);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
            player.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
            player.connection.send(new ClientboundSetTitleTextPacket(title));
        }
    }

    public static void sync(ServerPlayer player) {
        if (ServerPlayNetworking.canSend(player, SeasonSyncPayload.TYPE)) {
            ServerPlayNetworking.send(player,
                    new SeasonSyncPayload(SeasonState.season().ordinal(), SeasonState.day()));
        }
    }

    private static void syncAll(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) sync(player);
    }
}
