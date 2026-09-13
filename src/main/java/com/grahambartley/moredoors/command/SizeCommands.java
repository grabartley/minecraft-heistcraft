package com.grahambartley.moredoors.command;

import com.grahambartley.moredoors.config.BoundsViolation;
import com.grahambartley.moredoors.config.DoorBounds;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.MultiBlockConfig;
import com.grahambartley.moredoors.config.SizeBound;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class SizeCommands implements ConfigCommandSection {

  public static final String NODE = "size";
  public static final String SPLIT_OPTION = "splitWideDoorsIntoDoubleDoors";

  public static final String STATUS_KEY = "more-doors.command.status.size";

  private static final String VALUE = "value";

  private final ConfigCommandExecutor executor;

  public SizeCommands(final ConfigCommandExecutor executor) {
    this.executor = executor;
  }

  @Override
  public LiteralArgumentBuilder<ServerCommandSource> node() {
    final LiteralArgumentBuilder<ServerCommandSource> size =
        CommandManager.literal(NODE).requires(OperatorGate::allows);

    for (final SizeBound bound : SizeBound.values()) {
      size.then(
          CommandManager.literal(bound.optionName())
              .then(
                  CommandManager.argument(VALUE, IntegerArgumentType.integer(bound.lowest()))
                      .executes(context -> setBound(context, bound))));
    }

    size.then(
        CommandManager.literal(SPLIT_OPTION)
            .then(
                CommandManager.argument(VALUE, BoolArgumentType.bool())
                    .executes(this::setSplitting)));
    return size;
  }

  @Override
  public List<Text> statusLines(final MoreDoorsConfig config) {
    final MultiBlockConfig multiBlock = config.multiBlock();
    return List.of(
        Text.translatable(
            STATUS_KEY,
            multiBlock.minDoorHeight(),
            multiBlock.maxDoorHeight(),
            multiBlock.minDoorWidth(),
            multiBlock.maxDoorWidth(),
            Boolean.toString(multiBlock.splitWideDoorsIntoDoubleDoors())));
  }

  private int setBound(final CommandContext<ServerCommandSource> context, final SizeBound bound) {
    final int value = IntegerArgumentType.getInteger(context, VALUE);
    return executor.change(
        context.getSource(),
        bound.optionName(),
        Integer.toString(value),
        config -> proposeBound(config, bound, value));
  }

  private int setSplitting(final CommandContext<ServerCommandSource> context) {
    final boolean splitting = BoolArgumentType.getBool(context, VALUE);
    return executor.change(
        context.getSource(),
        SPLIT_OPTION,
        Boolean.toString(splitting),
        config ->
            ConfigChange.accepted(
                config.withMultiBlock(
                    config.multiBlock().withSplitWideDoorsIntoDoubleDoors(splitting))));
  }

  private static ConfigChange proposeBound(
      final MoreDoorsConfig config, final SizeBound bound, final int value) {
    final MultiBlockConfig multiBlock = config.multiBlock();
    final DoorBounds requested = bound.setOn(multiBlock.bounds(), value);
    final Optional<BoundsViolation> violation = requested.violation();
    return violation
        .<ConfigChange>map(
            reason -> ConfigChange.rejected(Text.translatable(reason.translationKey())))
        .orElseGet(
            () -> ConfigChange.accepted(config.withMultiBlock(multiBlock.withBounds(requested))));
  }
}
