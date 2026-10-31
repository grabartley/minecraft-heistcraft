package com.grahambartley.moredoors.structure;

import com.grahambartley.moredoors.attachment.DoorAttachmentListener;
import com.grahambartley.moredoors.attachment.DoorRemovalCause;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class DoorStructureBreakListener implements DoorAttachmentListener<DoorStructureLink> {

  @Override
  public void onRemoved(
      final ServerWorld world,
      final BlockPos pos,
      final BlockState removed,
      final DoorStructureLink link,
      final DoorRemovalCause cause) {
    if (cause != DoorRemovalCause.BROKEN || DoorStructureEdits.inProgress()) {
      return;
    }
    DoorStructureDismantler.shared().dismantleFrom(world, pos, removed, link);
  }
}
