package com.grahambartley.moredoors.command;

import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.PickDurations;
import com.grahambartley.moredoors.config.PickTier;
import com.grahambartley.moredoors.config.PickingConfig;
import com.grahambartley.moredoors.config.PickingViolation;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.List;
import java.util.Optional;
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
  public static final String PICK_DURATION_OPTION = "pickDuration";
  public static final String PICK_BREAK_CHANCE_OPTION = "pickBreakChance";
  public static final String MINIGAME_ENABLED_OPTION = "minigameEnabled";
  public static final String STATUS_KEY = "more-doors.command.status.locks";
  public static final String PICKING_STATUS_KEY = "more-doors.command.status.picking";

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
        .then(pickDurationNode())
        .then(
            CommandManager.literal(PICK_BREAK_CHANCE_OPTION)
                .then(
                    CommandManager.argument(
                            VALUE,
                            FloatArgumentType.floatArg(
                                PickingConfig.LOWEST_BREAK_CHANCE,
                                PickingConfig.HIGHEST_BREAK_CHANCE))
                        .executes(this::setPickBreakChance)))
        .then(toggle(LOCKS_ENABLED_OPTION, LockConfig::withLocksEnabled))
        .then(toggle(LOCKPICKING_ENABLED_OPTION, LockConfig::withLockpickingEnabled))
        .then(toggle(DROP_LOCK_ON_BREAK_OPTION, LockConfig::withDropLockOnBreak))
        .then(minigameToggle());
  }

  @Override
  public List<Text> statusLines(final MoreDoorsConfig config) {
    final LockConfig locks = config.locks();
    final PickDurations durations = locks.picking().durations();
    return List.of(
        Text.translatable(
            STATUS_KEY,
            Boolean.toString(locks.locksEnabled()),
            Boolean.toString(locks.lockpickingEnabled()),
            locks.keyringCapacity(),
            Boolean.toString(locks.dropLockOnBreak())),
        Text.translatable(
            PICKING_STATUS_KEY,
            durations.goldTicks(),
            durations.copperTicks(),
            durations.ironTicks(),
            durations.diamondTicks(),
            locks.picking().breakChance(),
            Boolean.toString(locks.picking().minigameEnabled())));
  }

  private LiteralArgumentBuilder<ServerCommandSource> pickDurationNode() {
    final LiteralArgumentBuilder<ServerCommandSource> duration =
        CommandManager.literal(PICK_DURATION_OPTION);
    for (final PickTier tier : PickTier.values()) {
      duration.then(
          CommandManager.literal(tier.optionName())
              .then(
                  CommandManager.argument(VALUE, IntegerArgumentType.integer())
                      .executes(context -> setPickDuration(context, tier))));
    }
    return duration;
  }

  private int setPickDuration(
      final CommandContext<ServerCommandSource> context, final PickTier tier) {
    final int ticks = IntegerArgumentType.getInteger(context, VALUE);
    return executor.change(
        context.getSource(),
        PICK_DURATION_OPTION + " " + tier.optionName(),
        Integer.toString(ticks),
        config -> proposeDuration(config, tier, ticks));
  }

  private int setPickBreakChance(final CommandContext<ServerCommandSource> context) {
    final float chance = FloatArgumentType.getFloat(context, VALUE);
    return executor.change(
        context.getSource(),
        PICK_BREAK_CHANCE_OPTION,
        Float.toString(chance),
        config ->
            ConfigChange.accepted(
                config.withLocks(
                    config.locks().withPicking(config.locks().picking().withBreakChance(chance)))));
  }

  private static ConfigChange proposeDuration(
      final MoreDoorsConfig config, final PickTier tier, final int ticks) {
    final LockConfig locks = config.locks();
    final PickDurations requested = tier.setOn(locks.picking().durations(), ticks);
    final Optional<PickingViolation> violation = requested.violation();
    return violation
        .<ConfigChange>map(
            reason -> ConfigChange.rejected(Text.translatable(reason.translationKey())))
        .orElseGet(
            () ->
                ConfigChange.accepted(
                    config.withLocks(locks.withPicking(locks.picking().withDurations(requested)))));
  }

  private LiteralArgumentBuilder<ServerCommandSource> minigameToggle() {
    return CommandManager.literal(MINIGAME_ENABLED_OPTION)
        .then(
            CommandManager.argument(VALUE, BoolArgumentType.bool())
                .executes(
                    context -> {
                      final boolean enabled = BoolArgumentType.getBool(context, VALUE);
                      return executor.change(
                          context.getSource(),
                          MINIGAME_ENABLED_OPTION,
                          Boolean.toString(enabled),
                          config ->
                              ConfigChange.accepted(
                                  config.withLocks(
                                      config
                                          .locks()
                                          .withPicking(
                                              config
                                                  .locks()
                                                  .picking()
                                                  .withMinigameEnabled(enabled)))));
                    }));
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
