package com.grahambartley.heistcraft.lock;

import com.grahambartley.heistcraft.block.PortcullisDoorBlock;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import net.minecraft.block.BlockState;

public enum LockFitting {
  TAKES_A_LOCK,
  NOT_LOCKABLE,
  WORKED_BY_A_LEVER,
  BUILT_IN;

  public static LockFitting of(final BlockState state, final HeistCraftConfig config) {
    if (state.getBlock() instanceof PortcullisDoorBlock) {
      return WORKED_BY_A_LEVER;
    }
    if (!LockableDoors.isLockable(state)) {
      return NOT_LOCKABLE;
    }
    return BuiltInLocks.isBuiltIn(state.getBlock(), config) ? BUILT_IN : TAKES_A_LOCK;
  }
}
