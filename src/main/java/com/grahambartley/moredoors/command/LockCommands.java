package com.grahambartley.moredoors.command;

import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.config.PickDurations;
import com.grahambartley.moredoors.config.option.LockOptions;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.List;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public final class LockCommands implements ConfigCommandSection {

  public static final String NODE = LockOptions.SECTION;
  public static final String STATUS_KEY = "more-doors.command.status.locks";
  public static final String PICKING_STATUS_KEY = "more-doors.command.status.picking";

  private final OptionCommandNodes options;

  public LockCommands(final ConfigCommandExecutor executor) {
    this.options = new OptionCommandNodes(executor);
  }

  @Override
  public LiteralArgumentBuilder<ServerCommandSource> node() {
    return options.section(LockOptions.section());
  }

  @Override
  public List<Text> statusLines(final MoreDoorsConfig config) {
    final LockConfig locks = config.locks();
    final PickDurations durations = locks.picking().durations();
    return List.of(
        Text.translatable(
            STATUS_KEY,
            Boolean.toString(locks.locksEnabled()),
            Boolean.toString(locks.lockpickingEnabled()),
            locks.keyringCapacity(),
            Boolean.toString(locks.dropLockOnBreak())),
        Text.translatable(
            PICKING_STATUS_KEY,
            durations.goldTicks(),
            durations.copperTicks(),
            durations.ironTicks(),
            durations.diamondTicks(),
            Boolean.toString(locks.picking().minigameEnabled())));
  }
}
