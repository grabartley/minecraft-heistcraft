package com.grahambartley.heistcraft.attachment;

import java.util.List;
import java.util.Objects;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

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
        || !AttachmentHolders.holds(removed.getBlock())
        || replacement.isOf(removed.getBlock())) {
      return;
    }
    final DoorRemovalCause cause = DoorRemovalCause.of(moved, replacement.isAir());
    for (final DoorAttachmentBinding<?> binding : registry.bindings()) {
      removeAt(binding, world, pos, removed, cause);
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
      final BlockState removed,
      final DoorRemovalCause cause) {
    binding.removeAt(DoorAttachments.of(world, binding.type()), world, pos, removed, cause);
  }

  private static <A> void moveAll(
      final DoorAttachmentBinding<A> binding,
      final ServerWorld world,
      final List<BlockPos> positions,
      final Direction direction) {
    binding.moveAll(DoorAttachments.of(world, binding.type()), world, positions, direction);
  }
}
