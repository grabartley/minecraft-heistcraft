package com.grahambartley.heistcraft.structure;

import com.grahambartley.heistcraft.attachment.DoorAttachmentListener;
import com.grahambartley.heistcraft.attachment.DoorRemovalCause;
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
