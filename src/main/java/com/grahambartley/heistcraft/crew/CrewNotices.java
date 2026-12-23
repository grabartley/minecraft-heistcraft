package com.grahambartley.heistcraft.crew;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class CrewNotices {

  private static final String PREFIX = "heistcraft.crew.";
  private static final String NEW_LEADER = "new_leader";

  private CrewNotices() {}

  public static void invited(final ServerPlayerEntity target, final ServerPlayerEntity leader) {
    final String command = "/heistcraft crew join " + leader.getGameProfile().getName();
    final MutableText accept =
        Text.translatable(PREFIX + "invite.accept")
            .styled(
                style ->
                    style
                        .withColor(Formatting.GREEN)
                        .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command))
                        .withHoverEvent(
                            new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.literal(command))));
    target.sendMessage(
        Text.translatable(PREFIX + "invite", leader.getDisplayName(), accept), false);
  }

  public static void joined(final MinecraftServer server, final UUID joiner) {
    Crews.of(server)
        .roster()
        .crewOf(joiner)
        .ifPresent(crew -> tell(server, crew, joiner, CrewOutcome.JOINED.key(), joiner));
  }

  public static void departed(
      final MinecraftServer server,
      final Crew before,
      final UUID departed,
      final CrewOutcome outcome) {
    final Optional<Crew> after = Crews.of(server).roster().byId(before.id());
    final ServerPlayerEntity gone = server.getPlayerManager().getPlayer(departed);
    if (gone != null && outcome == CrewOutcome.KICKED) {
      gone.sendMessage(
          Text.translatable(PREFIX + "you_were_kicked", CrewViews.nameOf(server, before.leader())),
          false);
    }
    after.ifPresent(
        crew -> {
          tell(server, crew, departed, outcome.key(), departed);
          if (!crew.leader().equals(before.leader())) {
            tell(server, crew, crew.leader(), NEW_LEADER, null);
          }
        });
  }

  public static Text founded() {
    return Text.translatable("heistcraft.command.crew." + CrewOutcome.CREATED.key());
  }

  public static void announce(final MinecraftServer server, final Crew crew, final Text message) {
    announce(server, crew, message, null);
  }

  public static Text listing(final MinecraftServer server, final Crew crew, final int maxSize) {
    final MutableText members = Text.empty();
    for (int i = 0; i < crew.members().size(); i++) {
      final UUID member = crew.members().get(i);
      if (i > 0) {
        members.append(", ");
      }
      final Text name = Text.literal(CrewViews.nameOf(server, member));
      members.append(
          member.equals(crew.leader())
              ? Text.translatable(PREFIX + "list.leader", name)
              : name.copy());
    }
    return Text.translatable(PREFIX + "list", crew.size(), maxSize, members);
  }

  private static void tell(
      final MinecraftServer server,
      final Crew crew,
      final UUID subject,
      final String key,
      final UUID skip) {
    final Text message =
        Text.translatable(PREFIX + key, CrewViews.nameOf(server, subject))
            .formatted(Formatting.GRAY);
    announce(server, crew, message, skip);
  }

  private static void announce(
      final MinecraftServer server, final Crew crew, final Text message, final UUID skip) {
    for (final UUID member : crew.members()) {
      final ServerPlayerEntity online = server.getPlayerManager().getPlayer(member);
      if (online != null && !member.equals(skip)) {
        online.sendMessage(message, false);
      }
    }
  }
}
