package com.grahambartley.moredoors.command;

import com.grahambartley.moredoors.config.AdvancementConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.option.AdvancementOptions;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.List;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class AdvancementCommands implements ConfigCommandSection {

  public static final String NODE = AdvancementOptions.SECTION;
  public static final String STATUS_KEY = "more-doors.command.status.advancements";

  private final OptionCommandNodes options;

  public AdvancementCommands(final ConfigCommandExecutor executor) {
    this.options = new OptionCommandNodes(executor);
  }

  @Override
  public LiteralArgumentBuilder<ServerCommandSource> node() {
    return options.section(AdvancementOptions.section());
  }

  @Override
  public List<Text> statusLines(final MoreDoorsConfig config) {
    final AdvancementConfig advancements = config.advancements();
    return List.of(
        Text.translatable(STATUS_KEY, advancements.goalXp(), advancements.challengeXp()));
  }
}
