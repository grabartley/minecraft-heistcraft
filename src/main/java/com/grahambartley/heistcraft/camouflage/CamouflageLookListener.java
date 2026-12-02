package com.grahambartley.heistcraft.camouflage;

import com.grahambartley.heistcraft.attachment.DoorAttachmentListener;
import com.grahambartley.heistcraft.attachment.DoorRemovalCause;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

final class CamouflageLookListener implements DoorAttachmentListener<LookGrid<BlockState>> {

  @Override
  public void onRemoved(
      final ServerWorld world,
      final BlockPos pos,
      final BlockState removed,
      final LookGrid<BlockState> attachment,
      final DoorRemovalCause cause) {
    CamouflageBroadcaster.shared().changed(world, CamouflageEntry.removed(pos));
  }
}
