package com.grahambartley.heistcraft.command;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.option.BooleanOption;
import com.grahambartley.heistcraft.config.option.ChoiceOption;
import com.grahambartley.heistcraft.config.option.ConfigOption;
import com.grahambartley.heistcraft.config.option.ConfigSection;
import com.grahambartley.heistcraft.config.option.IntOption;
import com.grahambartley.heistcraft.config.option.OptionIds;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.List;
import net.minecraft.command.CommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;

public final class OptionCommandNodes {

  private static final String VALUE = "value";

  private final ConfigCommandExecutor executor;

  public OptionCommandNodes(final ConfigCommandExecutor executor) {
    this.executor = executor;
  }

  public static String commandName(final ConfigSection<?> section, final ConfigOption<?> option) {
    return String.join(" ", OptionIds.segmentsAfter(section.id(), option.id()));
  }

  public LiteralArgumentBuilder<ServerCommandSource> section(
      final ConfigSection<HeistCraftConfig> section) {
    final LiteralArgumentBuilder<ServerCommandSource> group =
        CommandManager.literal(section.id()).requires(OperatorGate::allows);
    for (final ConfigOption<HeistCraftConfig> option : section.options()) {
      group.then(nested(section, option));
    }
    return group;
  }

  private ArgumentBuilder<ServerCommandSource, ?> nested(
      final ConfigSection<HeistCraftConfig> section, final ConfigOption<HeistCraftConfig> option) {
    final List<String> segments = OptionIds.segmentsAfter(section.id(), option.id());
    final String name = commandName(section, option);
    ArgumentBuilder<ServerCommandSource, ?> node = value(name, option);
    for (int depth = segments.size() - 1; depth >= 0; depth--) {
      node = CommandManager.literal(segments.get(depth)).then(node);
    }
    return node;
  }

  private ArgumentBuilder<ServerCommandSource, ?> value(
      final String name, final ConfigOption<HeistCraftConfig> option) {
    return switch (option) {
      case BooleanOption<HeistCraftConfig> flag ->
          CommandManager.argument(VALUE, BoolArgumentType.bool())
              .executes(
                  context ->
                      set(
                          context,
                          name,
                          flag,
                          Boolean.toString(BoolArgumentType.getBool(context, VALUE))));
      case IntOption<HeistCraftConfig> number ->
          CommandManager.argument(VALUE, IntegerArgumentType.integer(number.min(), number.max()))
              .executes(
                  context ->
                      set(
                          context,
                          name,
                          number,
                          Integer.toString(IntegerArgumentType.getInteger(context, VALUE))));
      case ChoiceOption<HeistCraftConfig> choice ->
          CommandManager.argument(VALUE, StringArgumentType.word())
              .suggests(
                  (context, builder) -> CommandSource.suggestMatching(choice.choices(), builder))
              .executes(
                  context ->
                      set(context, name, choice, StringArgumentType.getString(context, VALUE)));
    };
  }

  private int set(
      final CommandContext<ServerCommandSource> context,
      final String name,
      final ConfigOption<HeistCraftConfig> option,
      final String value) {
    return executor.change(
        context.getSource(), name, value, config -> option.propose(config, value));
  }
}
