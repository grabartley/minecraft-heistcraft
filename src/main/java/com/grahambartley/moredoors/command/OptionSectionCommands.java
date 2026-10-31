package com.grahambartley.moredoors.command;

import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.option.ConfigSection;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.List;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class OptionSectionCommands implements ConfigCommandSection {

  public static final String STATUS_PREFIX = "more-doors.command.status.";

  private final OptionCommandNodes options;
  private final ConfigSection<MoreDoorsConfig> section;

  public OptionSectionCommands(
      final ConfigCommandExecutor executor, final ConfigSection<MoreDoorsConfig> section) {
    this.options = new OptionCommandNodes(executor);
    this.section = section;
  }

  public static String statusKey(final ConfigSection<?> section) {
    return STATUS_PREFIX + section.id();
  }

  @Override
  public LiteralArgumentBuilder<ServerCommandSource> node() {
    return options.section(section);
  }

  @Override
  public List<Text> statusLines(final MoreDoorsConfig config) {
    final Object[] values =
        section.options().stream().map(option -> option.displayValue(config)).toArray();
    return List.of(Text.translatable(statusKey(section), values));
  }
}
