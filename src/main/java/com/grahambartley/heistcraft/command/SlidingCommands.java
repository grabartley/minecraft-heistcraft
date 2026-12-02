package com.grahambartley.heistcraft.command;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.SlidingDoorConfig;
import com.grahambartley.heistcraft.config.option.SlidingOptions;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.List;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class SlidingCommands implements ConfigCommandSection {

  public static final String NODE = SlidingOptions.SECTION;
  public static final String STATUS_KEY = "heistcraft.command.status.sliding";
  public static final String AUTOMATIC_STATUS_KEY = "heistcraft.command.status.automatic";

  private final OptionCommandNodes options;

  public SlidingCommands(final ConfigCommandExecutor executor) {
    this.options = new OptionCommandNodes(executor);
  }

  @Override
  public LiteralArgumentBuilder<ServerCommandSource> node() {
    return options.section(SlidingOptions.section());
  }

  @Override
  public List<Text> statusLines(final HeistCraftConfig config) {
    final SlidingDoorConfig sliding = config.slidingDoors();
    return List.of(
        Text.translatable(STATUS_KEY, Boolean.toString(sliding.slidingDoorsEnabled())),
        Text.translatable(
            AUTOMATIC_STATUS_KEY,
            Boolean.toString(sliding.automatic().enabled()),
            sliding.automatic().detectionDistance()));
  }
}
