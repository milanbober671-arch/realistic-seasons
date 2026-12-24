package com.realisticseasons;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import com.realisticseasons.world.Climate;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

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

        for (String name : new String[] {"season", "seasons"}) {
            dispatcher.register(Commands.literal(name)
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
        ServerLevel level = source.getLevel();
        ServerLevel overworld = source.getServer().overworld();
        BlockPos pos = BlockPos.containing(source.getPosition());
        int temperature = Climate.temperature(level, pos);
        long left = data.ticksLeft();
        boolean longDays = SeasonConfig.is("summerLongDays") && season == Season.SUMMER;
        long real = Countdown.realTicks(overworld.getDayTime(), left, longDays);

        source.sendSuccess(() -> Component.translatable("command.realisticseasons.info",
                Component.translatable(season.translationKey()), data.day(), SeasonConfig.seasonDays(),
                Component.translatable(season.next().translationKey())), false);
        source.sendSuccess(() -> Component.translatable("command.realisticseasons.countdown",
                left / Season.DAY_TICKS, Countdown.gameClock(left), Countdown.clock(real)), false);
        source.sendSuccess(() -> Component.translatable("command.realisticseasons.climate", temperature,
                Component.translatable(Climate.weather(level, pos, temperature).translationKey())), false);
        source.sendSuccess(() -> Component.translatable("command.realisticseasons.effects." + season.id), false);
        return 1;
    }
}
