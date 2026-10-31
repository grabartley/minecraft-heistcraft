package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.attachment.AttachmentHolders;
import com.grahambartley.moredoors.block.CamouflageDoorBlock;
import com.grahambartley.moredoors.block.SaloonDoorBlock;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import net.minecraft.block.BlockState;

public final class LockVisibility {

  private LockVisibility() {}

  public static boolean isDrawn(final BlockState state, final MoreDoorsConfig config) {
    return AttachmentHolders.holds(state.getBlock())
        && !(state.getBlock() instanceof SaloonDoorBlock)
        && TrapdoorLocks.enforced(config, state)
        && !BuiltInLocks.isBuiltIn(state.getBlock(), config)
        && !(config.camouflage().hidesLock() && CamouflageDoorBlock.isShut(state));
  }
}
