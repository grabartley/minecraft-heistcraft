package com.grahambartley.moredoors.attachment;

import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public interface DoorAttachmentListener<A> {

  void onRemoved(ServerWorld world, BlockPos pos, A attachment, DoorRemovalCause cause);

  default void onMoved(
      final ServerWorld world, final BlockPos from, final BlockPos to, final A attachment) {}

  static <A> DoorAttachmentListener<A> discarding() {
    return (world, pos, attachment, cause) -> {};
  }
}
