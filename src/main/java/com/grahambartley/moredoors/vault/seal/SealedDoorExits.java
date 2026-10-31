package com.grahambartley.moredoors.vault.seal;

import com.grahambartley.moredoors.lock.DoorLocks;
import com.grahambartley.moredoors.vault.site.VaultSites;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class SealedDoorExits {

  private SealedDoorExits() {}

  public static void freeFor(
      final ServerWorld world,
      final BlockPos anchor,
      final BlockState state,
      final PlayerEntity player) {
    if (SealedDoors.isSealed(state)
        && (VaultWards.isExempt(player) || isLeaving(world, anchor, state, player))) {
      DoorLocks.store(world)
          .get(anchor)
          .filter(lock -> lock.locked())
          .ifPresent(lock -> DoorLocks.put(world, anchor, lock.toggled()));
    }
  }

  private static boolean isLeaving(
      final ServerWorld world,
      final BlockPos anchor,
      final BlockState state,
      final PlayerEntity player) {
    final BlockPos standing = player.getBlockPos();
    return VaultSites.of(world).at(anchor).filter(site -> !site.run().retired()).stream()
        .flatMap(site -> site.wards().stream())
        .filter(ward -> ward.contains(standing))
        .anyMatch(ward -> onInnerSide(ward, anchor, state.get(DoorBlock.FACING), standing));
  }

  public static boolean onInnerSide(
      final BlockBox ward, final BlockPos door, final Direction facing, final BlockPos standing) {
    final Direction.Axis axis = facing.getAxis();
    final int fromDoor = standing.getComponentAlongAxis(axis) - door.getComponentAlongAxis(axis);
    final int wardFromDoor =
        ward.getCenter().getComponentAlongAxis(axis) - door.getComponentAlongAxis(axis);
    return fromDoor != 0 && Integer.signum(fromDoor) == Integer.signum(wardFromDoor);
  }
}
