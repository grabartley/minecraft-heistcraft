package com.grahambartley.moredoors.structure;

import com.grahambartley.moredoors.attachment.DoorAttachmentListener;
import com.grahambartley.moredoors.attachment.DoorRemovalCause;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class DoorStructureBreakListener implements DoorAttachmentListener<DoorStructureLink> {

  @Override
  public void onRemoved(
      final ServerWorld world,
      final BlockPos pos,
      final DoorStructureLink link,
      final DoorRemovalCause cause) {
    if (cause != DoorRemovalCause.BROKEN) {
      return;
    }
    DoorStructureDismantler.shared().dismantleFrom(world, pos, link);
  }
}
