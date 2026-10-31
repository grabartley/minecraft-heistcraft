package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.attachment.AttachmentHolders;
import com.grahambartley.moredoors.block.PortcullisDoorBlock;
import com.grahambartley.moredoors.block.SaloonDoorBlock;
import net.minecraft.block.BlockState;

public final class LockableDoors {

  private LockableDoors() {}

  public static boolean isLockable(final BlockState state) {
    return state != null
        && AttachmentHolders.holds(state.getBlock())
        && !(state.getBlock() instanceof SaloonDoorBlock)
        && !(state.getBlock() instanceof PortcullisDoorBlock);
  }
}
