package com.grahambartley.moredoors.command;

import com.grahambartley.moredoors.config.LootConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.option.LootOptions;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.List;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class LootCommands implements ConfigCommandSection {

  public static final String NODE = LootOptions.SECTION;
  public static final String STATUS_KEY = "more-doors.command.status.loot";

  private final OptionCommandNodes options;

  public LootCommands(final ConfigCommandExecutor executor) {
    this.options = new OptionCommandNodes(executor);
  }

  @Override
  public LiteralArgumentBuilder<ServerCommandSource> node() {
    return options.section(LootOptions.section());
  }

  @Override
  public List<Text> statusLines(final MoreDoorsConfig config) {
    final LootConfig loot = config.loot();
    return List.of(
        Text.translatable(
            STATUS_KEY,
            Boolean.toString(loot.worldLootEnabled()),
            loot.worldLootWeight(),
            Boolean.toString(loot.lockLootEnabled()),
            Boolean.toString(loot.pickLootEnabled())));
  }
}
