package com.grahambartley.moredoors.attachment;

import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

@FunctionalInterface
public interface DoorAttachmentListener<A> {

  void onRemoved(ServerWorld world, BlockPos pos, A attachment, DoorRemovalCause cause);

  static <A> DoorAttachmentListener<A> discarding() {
    return (world, pos, attachment, cause) -> {};
  }
}
