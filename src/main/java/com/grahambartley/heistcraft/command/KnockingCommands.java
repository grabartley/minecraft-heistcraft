package com.grahambartley.heistcraft.command;

import com.grahambartley.heistcraft.config.DoorbellConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.KnockConfig;
import com.grahambartley.heistcraft.config.option.KnockingOptions;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.List;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class KnockingCommands implements ConfigCommandSection {

  public static final String NODE = KnockingOptions.SECTION;
  public static final String KNOCK_STATUS_KEY = "heistcraft.command.status.knocking";
  public static final String DOORBELL_STATUS_KEY = "heistcraft.command.status.doorbells";

  private final OptionCommandNodes options;

  public KnockingCommands(final ConfigCommandExecutor executor) {
    this.options = new OptionCommandNodes(executor);
  }

  @Override
  public LiteralArgumentBuilder<ServerCommandSource> node() {
    return options.section(KnockingOptions.section());
  }

  @Override
  public List<Text> statusLines(final HeistCraftConfig config) {
    final KnockConfig knocks = config.knocking().knocks();
    final DoorbellConfig doorbells = config.knocking().doorbells();
    return List.of(
        Text.translatable(
            KNOCK_STATUS_KEY, Boolean.toString(knocks.enabled()), knocks.radius(), knocks.volume()),
        Text.translatable(
            DOORBELL_STATUS_KEY,
            Boolean.toString(doorbells.enabled()),
            doorbells.radius(),
            doorbells.volume(),
            doorbells.cooldownTicks()));
  }
}
