package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.block.SaloonDoorBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;

public final class LockableDoors {

  private LockableDoors() {}

  public static boolean isLockable(final BlockState state) {
    return state != null
        && state.getBlock() instanceof DoorBlock
        && !(state.getBlock() instanceof SaloonDoorBlock);
  }
}
