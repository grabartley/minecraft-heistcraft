package com.grahambartley.heistcraft.command;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.option.ConfigSection;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.List;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class OptionSectionCommands implements ConfigCommandSection {

  public static final String STATUS_PREFIX = "heistcraft.command.status.";

  private final OptionCommandNodes options;
  private final ConfigSection<HeistCraftConfig> section;

  public OptionSectionCommands(
      final ConfigCommandExecutor executor, final ConfigSection<HeistCraftConfig> section) {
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
  public List<Text> statusLines(final HeistCraftConfig config) {
    final Object[] values =
        section.options().stream().map(option -> option.displayValue(config)).toArray();
    return List.of(Text.translatable(statusKey(section), values));
  }
}
