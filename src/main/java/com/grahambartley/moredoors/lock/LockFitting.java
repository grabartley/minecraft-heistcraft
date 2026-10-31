package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.config.MoreDoorsConfig;
import net.minecraft.block.BlockState;

public enum LockFitting {
  TAKES_A_LOCK,
  NOT_LOCKABLE,
  BUILT_IN;

  public static LockFitting of(final BlockState state, final MoreDoorsConfig config) {
    if (!LockableDoors.isLockable(state)) {
      return NOT_LOCKABLE;
    }
    return BuiltInLocks.isBuiltIn(state.getBlock(), config) ? BUILT_IN : TAKES_A_LOCK;
  }
}
