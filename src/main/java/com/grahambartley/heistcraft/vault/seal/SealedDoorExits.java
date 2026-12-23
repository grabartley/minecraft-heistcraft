package com.grahambartley.heistcraft.vault.seal;

import com.grahambartley.heistcraft.door.DoorOperationGates;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.LockUseEvents;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import com.grahambartley.heistcraft.structure.DoorStructures;
import com.grahambartley.heistcraft.vault.clock.HeistClocks;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class SealedDoorExits {

  private SealedDoorExits() {}

  public static void register() {
    LockUseEvents.BEFORE_USE.register(SealedDoorExits::beforeUse);
  }

  private static boolean beforeUse(
      final ServerWorld world,
      final BlockPos anchor,
      final BlockState state,
      final PlayerEntity player) {
    if (letThrough(world, anchor, state, player)) {
      return true;
    }
    if (SealedDoors.isSealed(state) && isOpeningFromOutside(world, anchor, state, player)) {
      HeistClocks.start(world, anchor, player);
    }
    freeFor(world, anchor, state, player);
    return false;
  }

  private static boolean isOpeningFromOutside(
      final ServerWorld world,
      final BlockPos anchor,
      final BlockState state,
      final PlayerEntity player) {
    return !state.get(DoorBlock.OPEN)
        && DoorLocks.store(world).get(anchor).filter(DoorLock::locked).isEmpty()
        && !isLeaving(world, anchor, state, player);
  }

  public static void freeFor(
      final ServerWorld world,
      final BlockPos anchor,
      final BlockState state,
      final PlayerEntity player) {
    if (SealedDoors.isSealed(state) && isLeaving(world, anchor, state, player)) {
      DoorLocks.store(world)
          .get(anchor)
          .filter(lock -> lock.locked())
          .ifPresent(lock -> DoorLocks.put(world, anchor, lock.toggled()));
    }
  }

  public static boolean letThrough(
      final ServerWorld world,
      final BlockPos anchor,
      final BlockState state,
      final PlayerEntity player) {
    if (!SealedDoors.isSealed(state)
        || !VaultWards.isExempt(player)
        || DoorLocks.store(world).get(anchor).filter(DoorLock::locked).isEmpty()) {
      return false;
    }
    DoorStructures.at(world, anchor)
        .ifPresent(
            door ->
                DoorOperationGates.shared()
                    .ungated(
                        () ->
                            DoorStructureToggle.setOpen(
                                world, door, !DoorStructureToggle.isOpen(world, door), player)));
    return true;
  }

  private static boolean isLeaving(
      final ServerWorld world,
      final BlockPos anchor,
      final BlockState state,
      final PlayerEntity player) {
    final BlockPos standing = player.getBlockPos();
    return VaultSites.of(world).activeAt(anchor).stream()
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
