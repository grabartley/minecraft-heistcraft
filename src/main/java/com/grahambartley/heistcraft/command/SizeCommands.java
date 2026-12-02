package com.grahambartley.heistcraft.command;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.MultiBlockConfig;
import com.grahambartley.heistcraft.config.option.SizeOptions;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.List;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class SizeCommands implements ConfigCommandSection {

  public static final String NODE = SizeOptions.SECTION;

  public static final String STATUS_KEY = "heistcraft.command.status.size";

  private final OptionCommandNodes options;

  public SizeCommands(final ConfigCommandExecutor executor) {
    this.options = new OptionCommandNodes(executor);
  }

  @Override
  public LiteralArgumentBuilder<ServerCommandSource> node() {
    return options.section(SizeOptions.section());
  }

  @Override
  public List<Text> statusLines(final HeistCraftConfig config) {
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
}
