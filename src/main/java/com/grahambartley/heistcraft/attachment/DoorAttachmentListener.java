package com.grahambartley.heistcraft.attachment;

import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public interface DoorAttachmentListener<A> {

  void onRemoved(
      ServerWorld world, BlockPos pos, BlockState removed, A attachment, DoorRemovalCause cause);

  default void onVacated(final ServerWorld world, final BlockPos from) {}

  default void onLanded(final ServerWorld world, final BlockPos to, final A attachment) {}

  static <A> DoorAttachmentListener<A> discarding() {
    return (world, pos, removed, attachment, cause) -> {};
  }
}
