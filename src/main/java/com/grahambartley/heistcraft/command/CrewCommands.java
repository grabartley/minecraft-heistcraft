package com.grahambartley.heistcraft.command;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.crew.Crew;
import com.grahambartley.heistcraft.crew.CrewNotices;
import com.grahambartley.heistcraft.crew.CrewOutcome;
import com.grahambartley.heistcraft.crew.CrewRoster;
import com.grahambartley.heistcraft.crew.CrewSync;
import com.grahambartley.heistcraft.crew.CrewViews;
import com.grahambartley.heistcraft.crew.Crews;
import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiFunction;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.command.argument.GameProfileArgumentType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public final class CrewCommands {

  public static final String LITERAL = "crew";
  private static final String PLAYER = "player";
  private static final String LEADER = "leader";
  private static final SimpleCommandExceptionType ONE_PLAYER =
      new SimpleCommandExceptionType(Text.translatable("heistcraft.command.crew.one_player"));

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
                    CommandManager.argument(LEADER, GameProfileArgumentType.gameProfile())
                        .executes(CrewCommands::join)))
        .then(CommandManager.literal("leave").executes(CrewCommands::leave))
        .then(
            CommandManager.literal("kick")
                .then(
                    CommandManager.argument(PLAYER, GameProfileArgumentType.gameProfile())
                        .executes(CrewCommands::kick)))
        .then(CommandManager.literal("list").executes(CrewCommands::list));
  }

  private static int create(final CommandContext<ServerCommandSource> context)
      throws CommandSyntaxException {
    final ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
    return finish(context, change(player, (roster, me) -> roster.create(me)), Optional.empty());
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
    return finish(context, outcome, Optional.of(target.getUuid()));
  }

  private static int join(final CommandContext<ServerCommandSource> context)
      throws CommandSyntaxException {
    final ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
    final UUID leader = onePlayer(context, LEADER);
    final CrewOutcome outcome = change(player, (roster, me) -> roster.join(me, leader, maxSize()));
    if (outcome == CrewOutcome.JOINED) {
      CrewNotices.toCrew(player.getServer(), player.getUuid(), "joined", player.getUuid());
    }
    return finish(context, outcome, Optional.of(leader));
  }

  private static int leave(final CommandContext<ServerCommandSource> context)
      throws CommandSyntaxException {
    final ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
    final MinecraftServer server = player.getServer();
    final Optional<Crew> before = Crews.of(server).roster().crewOf(player.getUuid());
    final CrewOutcome outcome = change(player, (roster, me) -> roster.leave(me));
    if (outcome == CrewOutcome.LEFT) {
      CrewNotices.departed(server, before.orElseThrow(), player.getUuid(), "left");
    }
    return finish(context, outcome, Optional.empty());
  }

  private static int kick(final CommandContext<ServerCommandSource> context)
      throws CommandSyntaxException {
    final ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
    final MinecraftServer server = player.getServer();
    final UUID target = onePlayer(context, PLAYER);
    final Optional<Crew> before = Crews.of(server).roster().crewOf(player.getUuid());
    final CrewOutcome outcome = change(player, (roster, me) -> roster.kick(me, target));
    if (outcome == CrewOutcome.KICKED) {
      CrewNotices.departed(server, before.orElseThrow(), target, "kicked");
    }
    return finish(context, outcome, Optional.of(target));
  }

  private static int list(final CommandContext<ServerCommandSource> context)
      throws CommandSyntaxException {
    final ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
    final Optional<Crew> crew = Crews.of(player.getServer()).roster().crewOf(player.getUuid());
    if (crew.isEmpty()) {
      context.getSource().sendError(outcomeText(CrewOutcome.NOT_IN_CREW, Optional.empty(), player));
      return 0;
    }
    context
        .getSource()
        .sendFeedback(() -> CrewNotices.listing(player.getServer(), crew.get(), maxSize()), false);
    return Command.SINGLE_SUCCESS;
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
      final Optional<UUID> other) {
    final ServerCommandSource source = context.getSource();
    final Text text = outcomeText(outcome, other, source.getPlayer());
    if (outcome.succeeded()) {
      source.sendFeedback(() -> text, false);
      return Command.SINGLE_SUCCESS;
    }
    source.sendError(text);
    return 0;
  }

  private static Text outcomeText(
      final CrewOutcome outcome, final Optional<UUID> other, final ServerPlayerEntity player) {
    final String name = other.map(id -> CrewViews.nameOf(player.getServer(), id)).orElse("");
    return Text.translatable("heistcraft.command.crew." + outcome.key(), name, maxSize());
  }

  private static UUID onePlayer(
      final CommandContext<ServerCommandSource> context, final String argument)
      throws CommandSyntaxException {
    final Collection<GameProfile> profiles =
        GameProfileArgumentType.getProfileArgument(context, argument);
    if (profiles.size() != 1) {
      throw ONE_PLAYER.create();
    }
    return profiles.iterator().next().getId();
  }

  private static int maxSize() {
    return ServerConfigHolder.current().heists().crewMaxSize();
  }
}
