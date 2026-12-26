package pl.realisticseasons.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.Arrays;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.command.CommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import pl.realisticseasons.ClimateContext;
import pl.realisticseasons.config.ConfigManager;
import pl.realisticseasons.core.BodyTemperature;
import pl.realisticseasons.core.ClimateType;
import pl.realisticseasons.core.Season;
import pl.realisticseasons.core.SeasonCalendar;
import pl.realisticseasons.core.TemperatureModel;
import pl.realisticseasons.core.Weather;
import pl.realisticseasons.core.WeatherModel;
import pl.realisticseasons.world.SeasonManager;
import pl.realisticseasons.world.SeasonState;
import pl.realisticseasons.world.WeatherController;

public final class SeasonsCommand {
	private SeasonsCommand() {
	}

	public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
		LiteralArgumentBuilder<ServerCommandSource> set = admin("set");
		for (Season season : Season.values()) {
			set.then(CommandManager.literal(season.key()).executes(context -> {
				SeasonManager.setSeason(context.getSource().getServer(), season);
				return reply(context, Text.translatable("command.realisticseasons.set",
						Text.translatable("season.realisticseasons." + season.key())));
			}));
		}
		// Without an argument the command shows a clickable list for the current season.
		LiteralArgumentBuilder<ServerCommandSource> weather = admin("weather").executes(SeasonsCommand::weatherMenu);
		weather.then(CommandManager.argument("type", StringArgumentType.word())
				.suggests((context, builder) -> CommandSource.suggestMatching(available().map(Weather::key), builder))
				.executes(SeasonsCommand::chooseWeather));
		dispatcher.register(CommandManager.literal("seasons")
				.then(CommandManager.literal("info").executes(SeasonsCommand::info))
				.then(set)
				.then(weather)
				.then(length())
				.then(admin("skip").then(CommandManager.argument("days", IntegerArgumentType.integer(1, 3650)).executes(context -> {
					int days = IntegerArgumentType.getInteger(context, "days");
					SeasonManager.skipDays(context.getSource().getServer(), days);
					return reply(context, Text.translatable("command.realisticseasons.skip", days));
				})))
				.then(admin("reload").executes(context -> {
					int[] before = ConfigManager.get().lengths();
					boolean ok = ConfigManager.load();
					SeasonManager.applyLengths(context.getSource().getServer(), before);
					return reply(context, Text.translatable(ok ? "command.realisticseasons.reload"
							: "command.realisticseasons.reload_failed"));
				})));
	}

	/** {@code /seasons length} shows the lengths, {@code length <season|all> <days>} changes them. */
	private static LiteralArgumentBuilder<ServerCommandSource> length() {
		LiteralArgumentBuilder<ServerCommandSource> length = CommandManager.literal("length")
				.executes(SeasonsCommand::showLengths);
		for (Season season : Season.values()) {
			length.then(lengthTarget(season.key(), season));
		}
		length.then(lengthTarget("all", null));
		return length;
	}

	private static LiteralArgumentBuilder<ServerCommandSource> lengthTarget(String name, Season only) {
		return CommandManager.literal(name)
				.requires(canConfigure())
				.then(CommandManager.argument("days", IntegerArgumentType.integer(1, 1000)).executes(context -> {
					int days = IntegerArgumentType.getInteger(context, "days");
					if (!SeasonManager.setLength(context.getSource().getServer(), only, days)) {
						context.getSource().sendError(Text.translatable("command.realisticseasons.length.not_saved"));
					}
					return showLengths(context);
				}));
	}

	/** Operators, and in singleplayer also the owner of the world, with or without cheats. */
	private static Predicate<ServerCommandSource> canConfigure() {
		Predicate<ServerCommandSource> gamemaster =
				CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK);
		return source -> {
			ServerPlayerEntity player = source.getPlayer();
			return gamemaster.test(source) || player != null && source.getServer().isSingleplayer()
					&& source.getServer().isHost(player.getPlayerConfigEntry());
		};
	}

	private static int showLengths(CommandContext<ServerCommandSource> context) {
		int[] days = ConfigManager.get().lengths();
		line(context.getSource(), Text.translatable("command.realisticseasons.length", days[0], days[1], days[2], days[3]));
		return 1;
	}

	private static Stream<Weather> available() {
		Season season = SeasonManager.state() == null ? Season.SPRING : SeasonManager.date().season();
		return Arrays.stream(Weather.values()).filter(weather -> weather.allowedIn(season));
	}

	private static Text weatherName(Weather weather) {
		return Text.translatable("weather.realisticseasons." + weather.key());
	}

	private static Text seasonName(Season season) {
		return Text.translatable("season.realisticseasons." + season.key());
	}

	private static int weatherMenu(CommandContext<ServerCommandSource> context) {
		if (SeasonManager.state() == null) {
			return 0;
		}
		MutableText list = Text.translatable("command.realisticseasons.weather.choose",
				seasonName(SeasonManager.date().season()));
		available().forEach(type -> list.append(" ").append(Text.empty()
				.append("[").append(weatherName(type)).append("]")
				.styled(style -> style.withColor(Formatting.AQUA)
						.withClickEvent(new ClickEvent.RunCommand("/seasons weather " + type.key())))));
		line(context.getSource(), list);
		return 1;
	}

	private static int chooseWeather(CommandContext<ServerCommandSource> context) {
		ServerCommandSource source = context.getSource();
		SeasonState state = SeasonManager.state();
		if (state == null) {
			return 0;
		}
		String key = StringArgumentType.getString(context, "type");
		Weather type = Weather.fromKey(key);
		if (type == null) {
			source.sendError(Text.translatable("command.realisticseasons.weather.unknown", key));
			return 0;
		}
		Season season = SeasonManager.date().season();
		if (!type.allowedIn(season)) {
			source.sendError(Text.translatable("command.realisticseasons.weather.wrong_season",
					weatherName(type), seasonName(season)));
			return 0;
		}
		WeatherController.apply(source.getServer().getOverworld(), state, type, 6000);
		state.wind = WeatherModel.windTarget(type, season);
		source.getServer().getPlayerManager().getPlayerList().forEach(SeasonManager::sync);
		return reply(context, Text.translatable("command.realisticseasons.weather", weatherName(type)));
	}

	private static LiteralArgumentBuilder<ServerCommandSource> admin(String name) {
		return CommandManager.literal(name)
				.requires(CommandManager.requirePermissionLevel(CommandManager.GAMEMASTERS_CHECK));
	}

	private static int reply(CommandContext<ServerCommandSource> context, Text text) {
		context.getSource().sendFeedback(() -> text, true);
		return 1;
	}

	private static int info(CommandContext<ServerCommandSource> context) {
		ServerCommandSource source = context.getSource();
		SeasonState state = SeasonManager.state();
		if (state == null) {
			return 0;
		}
		SeasonCalendar.SeasonDate date = SeasonManager.date();
		ClimateContext.Snapshot snapshot = ClimateContext.get();
		var world = source.getServer().getOverworld();
		var pos = net.minecraft.util.math.BlockPos.ofFloored(source.getPosition());
		ClimateType climate = ClimateContext.climateOf(world.getBiome(pos));
		float temperature = TemperatureModel.ambient(climate, date.season(), date.progress(), world.getTimeOfDay(),
				pos.getY(), snapshot.weather(), snapshot.day());
		Weather local = state.weather.localise(date.season(), temperature, climate);
		long left = date.ticksRemaining();

		line(source, Text.translatable("command.realisticseasons.info.season",
				Text.translatable("season.realisticseasons." + date.season().key()), date.year() + 1));
		line(source, Text.translatable("hud.realisticseasons.day", date.day(), date.length()));
		line(source, Text.translatable("hud.realisticseasons.next",
				Text.translatable("season.realisticseasons." + date.season().next().key())));
		line(source, Text.translatable("hud.realisticseasons.change_in", date.daysRemaining(),
				String.format(Locale.ROOT, "%d:%02d", left / 20 / 60, left / 20 % 60)));
		line(source, Text.translatable("hud.realisticseasons.temperature", Math.round(temperature)));
		line(source, Text.translatable("hud.realisticseasons.weather",
				Text.translatable("weather.realisticseasons." + local.key())));
		line(source, Text.translatable("command.realisticseasons.info.wind", Math.round(state.wind * 100),
				Math.round(state.soilMoisture[climate.ordinal()] * 100),
				String.format(Locale.ROOT, "%.1f", state.snowDepth[climate.ordinal()])));
		ServerPlayerEntity player = source.getPlayer();
		if (player != null) {
			float body = state.bodyTemperature.getOrDefault(player.getUuidAsString(), BodyTemperature.NORMAL);
			line(source, Text.translatable("hud.realisticseasons.body", String.format(Locale.ROOT, "%.1f", body)));
		}
		return 1;
	}

	private static void line(ServerCommandSource source, Text text) {
		source.sendFeedback(() -> text, false);
	}
}
