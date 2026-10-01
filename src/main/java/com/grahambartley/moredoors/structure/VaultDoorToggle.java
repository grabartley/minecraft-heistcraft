package com.grahambartley.moredoors.structure;

import com.grahambartley.moredoors.block.VaultDoorBlock;
import com.grahambartley.moredoors.block.entity.VaultDoorBlockEntity;
import com.grahambartley.moredoors.door.DoorOperationGates;
import com.grahambartley.moredoors.door.SilentDoors;
import com.grahambartley.moredoors.sound.SoundCue;
import com.grahambartley.moredoors.sound.SoundPlayer;
import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public final class VaultDoorToggle {

  public static final int SWING_TICKS = 40;
  public static final float LANDING_PITCH = 0.6f;
  public static final int STEP_TICKS = 1;

  private VaultDoorToggle() {}

  public static boolean setOpen(
      final ServerWorld world,
      final DoorStructure structure,
      final boolean open,
      final Entity opener) {
    final BlockState origin = world.getBlockState(structure.origin());
    final Optional<VaultDoorBlockEntity> found = entityAt(world, structure);
    if (!(origin.getBlock() instanceof VaultDoorBlock block)
        || found.isEmpty()
        || found.get().motion().open() == open
        || DoorStructureEdits.inProgress()
        || !canHeadFor(world, structure, open)) {
      return false;
    }
    final VaultDoorBlockEntity entity = found.get();
    final long now = world.getTime();
    entity.setMotion(entity.motion().toward(open, now, SWING_TICKS));
    final boolean powered = origin.get(DoorBlock.POWERED);
    DoorStructureEdits.run(() -> spread(world, structure, block, open, powered));
    DoorStructureToggle.announce(world, structure, block, open, opener);
    world.scheduleBlockTick(structure.origin(), block, STEP_TICKS);
    return true;
  }

  public static boolean settle(final ServerWorld world, final DoorStructure structure) {
    final Optional<VaultDoorBlockEntity> found = entityAt(world, structure);
    final BlockState origin = world.getBlockState(structure.origin());
    if (found.isEmpty()
        || !(origin.getBlock() instanceof VaultDoorBlock block)
        || !origin.get(VaultDoorBlock.MOVING)) {
      return true;
    }
    final long now = world.getTime();
    if (!found.get().motion().settledAt(now)) {
      world.scheduleBlockTick(structure.origin(), block, STEP_TICKS);
      return false;
    }
    final boolean open = found.get().motion().open();
    final boolean powered = origin.get(DoorBlock.POWERED);
    DoorStructureEdits.run(
        () -> DoorStructureToggle.relocate(world, structure, block, row -> open, powered));
    if (!open && !SilentDoors.isSilent(block)) {
      SoundPlayer.shared()
          .atBlock(
              world,
              structure.origin(),
              SoundCue.block(SoundEvents.BLOCK_IRON_DOOR_CLOSE, 1.0f, LANDING_PITCH));
    }
    return true;
  }

  public static boolean canHeadFor(
      final ServerWorld world, final DoorStructure structure, final boolean open) {
    if (open) {
      return DoorOperationGates.shared().allowsOpening(world, structure.origin())
          && DoorStructureToggle.hasRoomToSwing(world, structure)
          && isClear(world, structure);
    }
    return hasRoomToClose(world, structure) && isClear(world, structure);
  }

  private static boolean hasRoomToClose(final ServerWorld world, final DoorStructure structure) {
    for (final BlockPos pos : structure.positions()) {
      if (!world.getBlockState(pos).isReplaceable()
          && !DoorStructureToggle.isOwnedBy(world, structure, pos)) {
        return false;
      }
    }
    return true;
  }

  public static boolean isClear(final ServerWorld world, final DoorStructure structure) {
    final int leaves = structure.isDouble() ? 2 : 1;
    for (int leaf = 0; leaf < leaves; leaf++) {
      if (!world
          .getOtherEntities(null, sweep(structure, leaf), SlidingDoorClearance::isInTheWay)
          .isEmpty()) {
        return false;
      }
    }
    return true;
  }

  public static Box sweep(final DoorStructure structure, final int leaf) {
    final int hinge = structure.hingeColumn(leaf);
    final int far =
        leaf == 0 ? structure.leafWidth(0) - 1 : structure.width() - structure.leafWidth(1);
    final int top = structure.height() - 1;
    return Box.enclosing(structure.posAt(hinge, 0), structure.posAt(far, top))
        .union(Box.enclosing(structure.posAt(hinge, 0), structure.openPosAt(far, top)));
  }

  private static void spread(
      final ServerWorld world,
      final DoorStructure structure,
      final VaultDoorBlock block,
      final boolean open,
      final boolean powered) {
    for (int column = 0; column < structure.width(); column++) {
      for (int row = 0; row < structure.height(); row++) {
        final BlockState cell = DoorStructurePlacer.stateFor(block, structure, column, row);
        final BlockPos closed = structure.posAt(column, row);
        if (structure.openPosAt(column, row).equals(closed)) {
          world.setBlockState(
              closed,
              cell.with(DoorBlock.OPEN, open)
                  .with(DoorBlock.POWERED, powered)
                  .with(VaultDoorBlock.MOVING, true),
              Block.NOTIFY_LISTENERS);
          continue;
        }
        world.setBlockState(
            closed,
            cell.with(DoorBlock.OPEN, false).with(DoorBlock.POWERED, powered),
            Block.NOTIFY_LISTENERS);
        world.setBlockState(
            structure.openPosAt(column, row),
            cell.with(DoorBlock.OPEN, true).with(DoorBlock.POWERED, powered),
            Block.NOTIFY_LISTENERS);
      }
    }
    DoorStructures.attachAt(world, structure, structure.reservedPositions());
  }

  private static Optional<VaultDoorBlockEntity> entityAt(
      final ServerWorld world, final DoorStructure structure) {
    return world.getBlockEntity(structure.origin()) instanceof VaultDoorBlockEntity entity
        ? Optional.of(entity)
        : Optional.empty();
  }
}
