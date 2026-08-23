package com.grahambartley.moredoors.attachment;

import java.util.List;
import java.util.Objects;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/**
 * Attachments belong to the door standing at a position, so when a door leaves that position they
 * leave with it. A mover that wants an attachment to travel relocates it first, and whatever it
 * leaves behind is removed rather than left pointing at empty air.
 */
public final class DoorAttachmentCleanup {

  private static final DoorAttachmentCleanup SHARED =
      new DoorAttachmentCleanup(DoorAttachmentRegistry.shared());

  private final DoorAttachmentRegistry registry;

  public DoorAttachmentCleanup(final DoorAttachmentRegistry registry) {
    this.registry = Objects.requireNonNull(registry, "registry");
  }

  public static DoorAttachmentCleanup shared() {
    return SHARED;
  }

  public void doorRemoved(
      final ServerWorld world,
      final BlockPos pos,
      final BlockState removed,
      final BlockState replacement,
      final boolean moved) {
    if (registry.isEmpty()
        || !(removed.getBlock() instanceof DoorBlock)
        || replacement.isOf(removed.getBlock())) {
      return;
    }
    final DoorRemovalCause cause = DoorRemovalCause.of(moved, replacement.isAir());
    for (final DoorAttachmentBinding<?> binding : registry.bindings()) {
      removeAt(binding, world, pos, cause);
    }
  }

  public void blocksMoved(
      final ServerWorld world, final List<BlockPos> positions, final Direction direction) {
    if (registry.isEmpty() || positions.isEmpty()) {
      return;
    }
    for (final DoorAttachmentBinding<?> binding : registry.bindings()) {
      moveAll(binding, world, positions, direction);
    }
  }

  private static <A> void removeAt(
      final DoorAttachmentBinding<A> binding,
      final ServerWorld world,
      final BlockPos pos,
      final DoorRemovalCause cause) {
    binding.removeAt(DoorAttachments.of(world, binding.type()), world, pos, cause);
  }

  private static <A> void moveAll(
      final DoorAttachmentBinding<A> binding,
      final ServerWorld world,
      final List<BlockPos> positions,
      final Direction direction) {
    binding.moveAll(DoorAttachments.of(world, binding.type()), positions, direction);
  }
}
