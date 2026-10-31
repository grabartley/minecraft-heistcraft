package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.config.LockConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import net.minecraft.block.BlockState;
import net.minecraft.block.TrapdoorBlock;

public final class TrapdoorLocks {

  private TrapdoorLocks() {}

  public static LockConfig rulesFor(final MoreDoorsConfig config, final BlockState state) {
    final boolean switchedOff =
        state.getBlock() instanceof TrapdoorBlock && !config.hatches().trapdoorLocksEnabled();
    return switchedOff ? config.locks().withLocksEnabled(false) : config.locks();
  }

  public static boolean enforced(final MoreDoorsConfig config, final BlockState state) {
    return rulesFor(config, state).locksEnabled();
  }
}
