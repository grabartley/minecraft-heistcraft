package com.grahambartley.moredoors.command;

import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.List;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class LockCommands implements ConfigCommandSection {

  public static final String NODE = "locks";
  public static final String KEYRING_CAPACITY_OPTION = "keyringCapacity";
  public static final String STATUS_KEY = "more-doors.command.status.locks";

  private static final String VALUE = "value";

  private final ConfigCommandExecutor executor;

  public LockCommands(final ConfigCommandExecutor executor) {
    this.executor = executor;
  }

  @Override
  public LiteralArgumentBuilder<ServerCommandSource> node() {
    return CommandManager.literal(NODE)
        .requires(OperatorGate::allows)
        .then(
            CommandManager.literal(KEYRING_CAPACITY_OPTION)
                .then(
                    CommandManager.argument(
                            VALUE,
                            IntegerArgumentType.integer(
                                LockConfig.SMALLEST_KEYRING_CAPACITY,
                                LockConfig.LARGEST_KEYRING_CAPACITY))
                        .executes(this::setKeyringCapacity)));
  }

  @Override
  public List<Text> statusLines(final MoreDoorsConfig config) {
    return List.of(Text.translatable(STATUS_KEY, config.locks().keyringCapacity()));
  }

  private int setKeyringCapacity(final CommandContext<ServerCommandSource> context) {
    final int capacity = IntegerArgumentType.getInteger(context, VALUE);
    return executor.change(
        context.getSource(),
        KEYRING_CAPACITY_OPTION,
        Integer.toString(capacity),
        config ->
            ConfigChange.accepted(config.withLocks(config.locks().withKeyringCapacity(capacity))));
  }
}
