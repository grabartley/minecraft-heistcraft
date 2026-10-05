package com.grahambartley.moredoors.command;

import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.SlidingDoorConfig;
import com.grahambartley.moredoors.config.option.SlidingOptions;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.List;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class SlidingCommands implements ConfigCommandSection {

  public static final String NODE = SlidingOptions.SECTION;
  public static final String STATUS_KEY = "more-doors.command.status.sliding";
  public static final String AUTOMATIC_STATUS_KEY = "more-doors.command.status.automatic";

  private final OptionCommandNodes options;

  public SlidingCommands(final ConfigCommandExecutor executor) {
    this.options = new OptionCommandNodes(executor);
  }

  @Override
  public LiteralArgumentBuilder<ServerCommandSource> node() {
    return options.section(SlidingOptions.section());
  }

  @Override
  public List<Text> statusLines(final MoreDoorsConfig config) {
    final SlidingDoorConfig sliding = config.slidingDoors();
    return List.of(
        Text.translatable(
            STATUS_KEY,
            Boolean.toString(sliding.slidingDoorsEnabled()),
            sliding.slideTicksPerBlock()),
        Text.translatable(
            AUTOMATIC_STATUS_KEY,
            Boolean.toString(sliding.automatic().enabled()),
            sliding.automatic().detectionDistance()));
  }
}
