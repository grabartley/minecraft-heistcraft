package com.grahambartley.heistcraft.lock;

import com.grahambartley.heistcraft.attachment.AttachmentHolders;
import com.grahambartley.heistcraft.block.PortcullisDoorBlock;
import com.grahambartley.heistcraft.block.SaloonDoorBlock;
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
