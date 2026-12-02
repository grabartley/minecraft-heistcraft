package com.grahambartley.heistcraft.lock;

import com.grahambartley.heistcraft.attachment.AttachmentHolders;
import com.grahambartley.heistcraft.block.CamouflageDoorBlock;
import com.grahambartley.heistcraft.block.SaloonDoorBlock;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import net.minecraft.block.BlockState;

public final class LockVisibility {

  private LockVisibility() {}

  public static boolean isDrawn(final BlockState state, final HeistCraftConfig config) {
    return AttachmentHolders.holds(state.getBlock())
        && !(state.getBlock() instanceof SaloonDoorBlock)
        && TrapdoorLocks.enforced(config, state)
        && !BuiltInLocks.isBuiltIn(state.getBlock(), config)
        && !(config.camouflage().hidesLock() && CamouflageDoorBlock.isShut(state));
  }
}
