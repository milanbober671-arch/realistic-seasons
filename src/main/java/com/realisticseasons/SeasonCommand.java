package com.realisticseasons;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public final class SeasonCommand {
    private SeasonCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> set = Commands.literal("set")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS));
        for (Season season : Season.values()) {
            set.then(Commands.literal(season.id).executes(ctx -> {
                SeasonManager.change(ctx.getSource().getServer(), season);
                return show(ctx.getSource());
            }));
        }

        dispatcher.register(Commands.literal("season")
                .executes(ctx -> show(ctx.getSource()))
                .then(set)
                .then(Commands.literal("next")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .executes(ctx -> {
                            SeasonData data = SeasonData.get(ctx.getSource().getServer());
                            SeasonManager.change(ctx.getSource().getServer(), data.season().next());
                            return show(ctx.getSource());
                        }))
                .then(Commands.literal("info").executes(ctx -> info(ctx.getSource()))));
    }

    private static int show(CommandSourceStack source) {
        SeasonData data = SeasonData.get(source.getServer());
        source.sendSuccess(() -> Component.translatable("command.realisticseasons.current",
                Component.translatable(data.season().translationKey())), false);
        return 1;
    }

    private static int info(CommandSourceStack source) {
        SeasonData data = SeasonData.get(source.getServer());
        Season season = data.season();
        source.sendSuccess(() -> Component.translatable("command.realisticseasons.info",
                Component.translatable(season.translationKey()),
                data.day(), Season.DAYS,
                Season.DAYS - data.day() + 1,
                season.temperature(data.day()),
                Component.translatable(season.next().translationKey())), false);
        source.sendSuccess(() -> Component.translatable("command.realisticseasons.effects." + season.id), false);
        return 1;
    }
}
