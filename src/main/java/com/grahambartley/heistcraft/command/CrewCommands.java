package com.grahambartley.heistcraft.command;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.crew.Crew;
import com.grahambartley.heistcraft.crew.CrewNotices;
import com.grahambartley.heistcraft.crew.CrewOutcome;
import com.grahambartley.heistcraft.crew.CrewRoster;
import com.grahambartley.heistcraft.crew.CrewSync;
import com.grahambartley.heistcraft.crew.CrewViews;
import com.grahambartley.heistcraft.crew.Crews;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.command.CommandSource;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public final class CrewCommands {

  public static final String LITERAL = "crew";
  private static final String PLAYER = "player";
  private static final String MEMBER = "member";

  private CrewCommands() {}

  public static LiteralArgumentBuilder<ServerCommandSource> node() {
    return CommandManager.literal(LITERAL)
        .then(CommandManager.literal("create").executes(CrewCommands::create))
        .then(
            CommandManager.literal("invite")
                .then(
                    CommandManager.argument(PLAYER, EntityArgumentType.player())
                        .executes(CrewCommands::invite)))
        .then(
            CommandManager.literal("join")
                .then(
                    CommandManager.argument(MEMBER, StringArgumentType.word())
                        .suggests(names(CrewCommands::invitingMembers))
                        .executes(CrewCommands::join)))
        .then(CommandManager.literal("leave").executes(CrewCommands::leave))
        .then(
            CommandManager.literal("kick")
                .then(
                    CommandManager.argument(PLAYER, StringArgumentType.word())
                        .suggests(names(CrewCommands::kickableMembers))
                        .executes(CrewCommands::kick)))
        .then(CommandManager.literal("list").executes(CrewCommands::list));
  }

  private static int create(final CommandContext<ServerCommandSource> context)
      throws CommandSyntaxException {
    final ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
    return finish(context, change(player, (roster, me) -> roster.create(me)), "");
  }

  private static int invite(final CommandContext<ServerCommandSource> context)
      throws CommandSyntaxException {
    final ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
    final ServerPlayerEntity target = EntityArgumentType.getPlayer(context, PLAYER);
    final CrewOutcome outcome =
        change(player, (roster, me) -> roster.invite(me, target.getUuid(), maxSize()));
    if (outcome == CrewOutcome.INVITED) {
      CrewNotices.invited(target, player);
    }
    return finish(context, outcome, target.getGameProfile().getName());
  }

  private static int join(final CommandContext<ServerCommandSource> context)
      throws CommandSyntaxException {
    final ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
    final String name = StringArgumentType.getString(context, MEMBER);
    final Optional<UUID> found = named(player.getServer(), allMembers(player.getServer()), name);
    final UUID member = found.orElseGet(UUID::randomUUID);
    final CrewOutcome outcome = change(player, (roster, me) -> roster.join(me, member, maxSize()));
    if (outcome == CrewOutcome.JOINED) {
      CrewNotices.joined(player.getServer(), player.getUuid());
    }
    return finish(context, outcome, shown(player.getServer(), found, name));
  }

  private static int leave(final CommandContext<ServerCommandSource> context)
      throws CommandSyntaxException {
    final ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
    final MinecraftServer server = player.getServer();
    final Optional<Crew> before = Crews.of(server).roster().crewOf(player.getUuid());
    final CrewOutcome outcome = change(player, (roster, me) -> roster.leave(me));
    if (outcome == CrewOutcome.LEFT) {
      CrewNotices.departed(server, before.orElseThrow(), player.getUuid(), outcome);
    }
    return finish(context, outcome, "");
  }

  private static int kick(final CommandContext<ServerCommandSource> context)
      throws CommandSyntaxException {
    final ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
    final MinecraftServer server = player.getServer();
    final String name = StringArgumentType.getString(context, PLAYER);
    final Optional<Crew> before = Crews.of(server).roster().crewOf(player.getUuid());
    final Optional<UUID> found =
        named(server, before.stream().flatMap(crew -> crew.members().stream()), name);
    final UUID target = found.orElseGet(UUID::randomUUID);
    final CrewOutcome outcome = change(player, (roster, me) -> roster.kick(me, target));
    if (outcome == CrewOutcome.KICKED) {
      CrewNotices.departed(server, before.orElseThrow(), target, outcome);
    }
    return finish(context, outcome, shown(server, found, name));
  }

  private static int list(final CommandContext<ServerCommandSource> context)
      throws CommandSyntaxException {
    final ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
    final Optional<Crew> crew = Crews.of(player.getServer()).roster().crewOf(player.getUuid());
    if (crew.isEmpty()) {
      return finish(context, CrewOutcome.NOT_IN_CREW, "");
    }
    context
        .getSource()
        .sendFeedback(() -> CrewNotices.listing(player.getServer(), crew.get(), maxSize()), false);
    return Command.SINGLE_SUCCESS;
  }

  private static Stream<UUID> allMembers(final MinecraftServer server) {
    return Crews.of(server).roster().all().stream().flatMap(crew -> crew.members().stream());
  }

  private static Stream<UUID> invitingMembers(final ServerPlayerEntity player) {
    return Crews.of(player.getServer()).roster().all().stream()
        .filter(crew -> crew.invited().contains(player.getUuid()))
        .flatMap(crew -> crew.members().stream());
  }

  private static Stream<UUID> kickableMembers(final ServerPlayerEntity player) {
    return Crews.of(player.getServer()).roster().crewOf(player.getUuid()).stream()
        .flatMap(crew -> crew.members().stream())
        .filter(member -> !member.equals(player.getUuid()));
  }

  private static Optional<UUID> named(
      final MinecraftServer server, final Stream<UUID> members, final String name) {
    return members
        .filter(member -> CrewViews.nameOf(server, member).equalsIgnoreCase(name))
        .findFirst();
  }

  private static String shown(
      final MinecraftServer server, final Optional<UUID> found, final String typed) {
    return found.map(member -> CrewViews.nameOf(server, member)).orElse(typed);
  }

  private static SuggestionProvider<ServerCommandSource> names(
      final Function<ServerPlayerEntity, Stream<UUID>> members) {
    return (context, builder) -> {
      final ServerPlayerEntity player = context.getSource().getPlayer();
      if (player == null) {
        return builder.buildFuture();
      }
      return CommandSource.suggestMatching(
          members.apply(player).map(member -> CrewViews.nameOf(player.getServer(), member)),
          builder);
    };
  }

  private static CrewOutcome change(
      final ServerPlayerEntity player, final BiFunction<CrewRoster, UUID, CrewOutcome> change) {
    final CrewOutcome outcome =
        Crews.of(player.getServer()).change(roster -> change.apply(roster, player.getUuid()));
    if (outcome.succeeded()) {
      CrewSync.refresh(player.getServer());
    }
    return outcome;
  }

  private static int finish(
      final CommandContext<ServerCommandSource> context,
      final CrewOutcome outcome,
      final String name) {
    final ServerCommandSource source = context.getSource();
    final Text text =
        Text.translatable("heistcraft.command.crew." + outcome.key(), name, maxSize());
    if (outcome.succeeded()) {
      source.sendFeedback(() -> text, false);
      return Command.SINGLE_SUCCESS;
    }
    source.sendError(text);
    return 0;
  }

  private static int maxSize() {
    return ServerConfigHolder.current().heists().crewMaxSize();
  }
}
