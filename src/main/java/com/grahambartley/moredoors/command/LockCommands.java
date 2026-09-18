package com.grahambartley.moredoors.command;

import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class LockCommands implements ConfigCommandSection {

  public static final String NODE = "locks";
  public static final String KEYRING_CAPACITY_OPTION = "keyringCapacity";
  public static final String LOCKS_ENABLED_OPTION = "locksEnabled";
  public static final String LOCKPICKING_ENABLED_OPTION = "lockpickingEnabled";
  public static final String DROP_LOCK_ON_BREAK_OPTION = "dropLockOnBreak";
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
                        .executes(this::setKeyringCapacity)))
        .then(toggle(LOCKS_ENABLED_OPTION, LockConfig::withLocksEnabled))
        .then(toggle(LOCKPICKING_ENABLED_OPTION, LockConfig::withLockpickingEnabled))
        .then(toggle(DROP_LOCK_ON_BREAK_OPTION, LockConfig::withDropLockOnBreak));
  }

  @Override
  public List<Text> statusLines(final MoreDoorsConfig config) {
    final LockConfig locks = config.locks();
    return List.of(
        Text.translatable(
            STATUS_KEY,
            Boolean.toString(locks.locksEnabled()),
            Boolean.toString(locks.lockpickingEnabled()),
            locks.keyringCapacity(),
            Boolean.toString(locks.dropLockOnBreak())));
  }

  private LiteralArgumentBuilder<ServerCommandSource> toggle(
      final String option, final BiFunction<LockConfig, Boolean, LockConfig> change) {
    return CommandManager.literal(option)
        .then(
            CommandManager.argument(VALUE, BoolArgumentType.bool())
                .executes(context -> setFlag(context, option, change)));
  }

  private int setFlag(
      final CommandContext<ServerCommandSource> context,
      final String option,
      final BiFunction<LockConfig, Boolean, LockConfig> change) {
    final boolean value = BoolArgumentType.getBool(context, VALUE);
    return executor.change(
        context.getSource(),
        option,
        Boolean.toString(value),
        config -> ConfigChange.accepted(config.withLocks(change.apply(config.locks(), value))));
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
