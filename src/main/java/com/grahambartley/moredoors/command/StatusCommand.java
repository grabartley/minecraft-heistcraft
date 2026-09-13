package com.grahambartley.moredoors.command;

import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.List;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class StatusCommand {

  public static final String NODE = "status";

  public static final String HEADER_KEY = "more-doors.command.status.header";

  private final List<ConfigCommandSection> sections;

  public StatusCommand(final List<ConfigCommandSection> sections) {
    this.sections = List.copyOf(sections);
  }

  public LiteralArgumentBuilder<ServerCommandSource> node() {
    return CommandManager.literal(NODE).executes(this::report);
  }

  private int report(final CommandContext<ServerCommandSource> context) {
    final ServerCommandSource source = context.getSource();
    final MoreDoorsConfig config = ServerConfigHolder.current();

    source.sendFeedback(() -> Text.translatable(HEADER_KEY), false);
    for (final ConfigCommandSection section : sections) {
      for (final Text line : section.statusLines(config)) {
        source.sendFeedback(() -> line, false);
      }
    }
    return Command.SINGLE_SUCCESS;
  }
}
