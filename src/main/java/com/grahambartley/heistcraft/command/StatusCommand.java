package com.grahambartley.heistcraft.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.List;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class StatusCommand {

  public static final String NODE = "status";
  public static final String HEADER_KEY = "heistcraft.command.status.header";

  private final ConfigCommandExecutor executor;
  private final List<ConfigCommandSection> sections;

  public StatusCommand(
      final ConfigCommandExecutor executor, final List<ConfigCommandSection> sections) {
    this.executor = executor;
    this.sections = List.copyOf(sections);
  }

  public LiteralArgumentBuilder<ServerCommandSource> node() {
    return CommandManager.literal(NODE).executes(this::report);
  }

  private int report(final CommandContext<ServerCommandSource> context) {
    final ServerCommandSource source = context.getSource();
    return executor.read(
        source,
        config -> {
          source.sendFeedback(() -> Text.translatable(HEADER_KEY), false);
          for (final ConfigCommandSection section : sections) {
            for (final Text line : section.statusLines(config)) {
              source.sendFeedback(() -> line, false);
            }
          }
        });
  }
}
