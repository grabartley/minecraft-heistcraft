package com.grahambartley.moredoors.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.List;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;

public final class MoreDoorsCommands {

  public static final String ROOT = "moredoors";

  private MoreDoorsCommands() {}

  public static void register() {
    CommandRegistrationCallback.EVENT.register(
        (dispatcher, registryAccess, environment) -> dispatcher.register(tree()));
  }

  public static LiteralArgumentBuilder<ServerCommandSource> tree() {
    final List<ConfigCommandSection> sections = sections();
    final LiteralArgumentBuilder<ServerCommandSource> root = CommandManager.literal(ROOT);

    root.then(new StatusCommand(sections).node());
    for (final ConfigCommandSection section : sections) {
      root.then(section.node());
    }
    return root;
  }

  public static List<ConfigCommandSection> sections() {
    return List.of(new SizeCommands());
  }
}
