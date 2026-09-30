package com.grahambartley.moredoors.command;

import com.grahambartley.moredoors.config.DoorbellConfig;
import com.grahambartley.moredoors.config.KnockConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.option.KnockingOptions;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.List;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class KnockingCommands implements ConfigCommandSection {

  public static final String NODE = KnockingOptions.SECTION;
  public static final String KNOCK_STATUS_KEY = "more-doors.command.status.knocking";
  public static final String DOORBELL_STATUS_KEY = "more-doors.command.status.doorbells";

  private final OptionCommandNodes options;

  public KnockingCommands(final ConfigCommandExecutor executor) {
    this.options = new OptionCommandNodes(executor);
  }

  @Override
  public LiteralArgumentBuilder<ServerCommandSource> node() {
    return options.section(KnockingOptions.section());
  }

  @Override
  public List<Text> statusLines(final MoreDoorsConfig config) {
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
