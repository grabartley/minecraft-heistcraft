package com.grahambartley.moredoors.structure;

import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.block.StructureBlock;
import com.grahambartley.moredoors.door.DoorOperationGates;
import com.grahambartley.moredoors.door.SilentDoors;
import com.grahambartley.moredoors.frame.RefusalFeedback;
import com.grahambartley.moredoors.frame.RefusalReason;
import com.grahambartley.moredoors.network.DoorSwingBroadcaster;
import com.grahambartley.moredoors.sound.SoundCue;
import com.grahambartley.moredoors.sound.SoundPlayer;
import java.util.List;
import java.util.Set;
import java.util.function.IntPredicate;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.event.GameEvent;

public final class DoorStructureToggle {

  public static final int POWER_RECHECK_TICKS = 4;

  private DoorStructureToggle() {}

  public static boolean isOpen(final ServerWorld world, final DoorStructure structure) {
    final BlockState state = world.getBlockState(structure.origin());
    return state.getBlock() instanceof StructureBlock && state.get(DoorBlock.OPEN);
  }

  public static boolean hasRoomToSwing(final ServerWorld world, final DoorStructure structure) {
    return hasRoomFor(world, structure, row -> true);
  }

  public static void tellNoRoomToSwing(final Entity player) {
    RefusalFeedback.give(player, RefusalReason.NO_ROOM_TO_SWING);
  }

  public static boolean flip(
      final ServerWorld world, final DoorStructure structure, final Entity opener) {
    return setOpen(world, structure, !isOpen(world, structure), opener);
  }

  public static boolean setOpen(
      final ServerWorld world,
      final DoorStructure structure,
      final boolean open,
      final Entity opener) {
    final BlockState origin = world.getBlockState(structure.origin());
    return origin.getBlock() instanceof StructureBlock block
        && block.setStructureOpen(world, structure, open, opener);
  }

  public static boolean swing(
      final ServerWorld world,
      final DoorStructure structure,
      final boolean open,
      final Entity opener) {
    final BlockState origin = world.getBlockState(structure.origin());
    if (!(origin.getBlock() instanceof BaseDoorBlock) || origin.get(DoorBlock.OPEN) == open) {
      return false;
    }
    return arrange(world, structure, row -> open, open, opener);
  }

  public static boolean isRowOpen(
      final ServerWorld world, final DoorStructure structure, final int row) {
    final BlockState hinge = world.getBlockState(structure.posAt(0, row));
    return hinge.getBlock() instanceof StructureBlock && hinge.get(DoorBlock.OPEN);
  }

  public static boolean arrange(
      final ServerWorld world,
      final DoorStructure structure,
      final IntPredicate openRows,
      final boolean opening,
      final Entity opener) {
    BlockState origin = world.getBlockState(structure.origin());
    if (!(origin.getBlock() instanceof BaseDoorBlock block)
        || (opening && !hasRoomFor(world, structure, openRows))
        || (opening && !DoorOperationGates.shared().allowsOpening(world, structure.origin()))) {
      return false;
    }
    reclaimDoorway(world, structure, openRows);
    origin = world.getBlockState(structure.origin());
    if (!(origin.getBlock() instanceof BaseDoorBlock)) {
      return false;
    }
    if (!opening && isArrangedAs(world, structure, openRows)) {
      return true;
    }
    final boolean powered = origin.get(DoorBlock.POWERED);
    final boolean[] wasOpen = openRows(world, structure);
    if (!DoorStructureEdits.run(() -> relocate(world, structure, block, openRows, powered))) {
      return false;
    }
    DoorSwingBroadcaster.shared()
        .swung(
            world,
            DoorSwings.between(block, structure, row -> wasOpen[row], openRows, world.getTime()));
    if (openRows.test(0)) {
      world.scheduleBlockTick(structure.origin(), block, POWER_RECHECK_TICKS);
    }
    announce(world, structure, block, opening, opener);
    return true;
  }

  public static boolean isArrangedAs(
      final ServerWorld world, final DoorStructure structure, final IntPredicate openRows) {
    for (int row = 0; row < structure.height(); row++) {
      if (isRowOpen(world, structure, row) != openRows.test(row)) {
        return false;
      }
    }
    return true;
  }

  private static boolean[] openRows(final ServerWorld world, final DoorStructure structure) {
    final boolean[] open = new boolean[structure.height()];
    for (int row = 0; row < structure.height(); row++) {
      open[row] = isRowOpen(world, structure, row);
    }
    return open;
  }

  public static boolean isDoorwayClear(final ServerWorld world, final DoorStructure structure) {
    for (final BlockPos pos : structure.positions()) {
      if (!world.getBlockState(pos).isReplaceable() && !isOwnedBy(world, structure, pos)) {
        return false;
      }
    }
    return true;
  }

  public static boolean hasRoomFor(
      final ServerWorld world, final DoorStructure structure, final IntPredicate openRows) {
    final Set<BlockPos> doorway = Set.copyOf(structure.positions());
    for (int column = 0; column < structure.width(); column++) {
      for (int row = 0; row < structure.height(); row++) {
        final BlockPos pos = structure.openPosAt(column, row);
        if (openRows.test(row)
            && !doorway.contains(pos)
            && !world.getBlockState(pos).isReplaceable()
            && !isOwnedBy(world, structure, pos)) {
          return false;
        }
      }
    }
    return true;
  }

  public static void announce(
      final ServerWorld world,
      final DoorStructure structure,
      final StructureBlock block,
      final boolean open,
      final Entity opener) {
    block.onHeading(world, structure, open);
    if (open) {
      DoorOpenings.shared().opened(world, structure, opener);
    }
    if (!SilentDoors.isSilent(world.getBlockState(structure.origin()).getBlock())) {
      soundMotion(world, structure, block, open, opener);
    }
  }

  private static void soundMotion(
      final ServerWorld world,
      final DoorStructure structure,
      final StructureBlock block,
      final boolean open,
      final Entity opener) {
    if (!block.soundsItsOwnMovement()) {
      final BlockSetType sounds = block.getBlockSetType();
      SoundPlayer.shared()
          .atBlock(
              world,
              structure.origin(),
              SoundCue.block(
                  open ? sounds.doorOpen() : sounds.doorClose(),
                  1.0f,
                  world.getRandom().nextFloat() * 0.1f + 0.9f));
    }
    world.emitGameEvent(
        opener, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, structure.origin());
  }

  private static void reclaimDoorway(
      final ServerWorld world, final DoorStructure structure, final IntPredicate openRows) {
    final Set<BlockPos> held = Set.copyOf(structure.openPositions());
    for (int column = 0; column < structure.width(); column++) {
      for (int row = 0; row < structure.height(); row++) {
        if (openRows.test(row)) {
          continue;
        }
        if (!isOwnedBy(world, structure, structure.origin())) {
          return;
        }
        final BlockPos pos = structure.posAt(column, row);
        if (!held.contains(pos)
            && !world.getBlockState(pos).isReplaceable()
            && !isOwnedBy(world, structure, pos)) {
          world.breakBlock(pos, true);
        }
      }
    }
  }

  public static boolean isOwnedBy(
      final ServerWorld world, final DoorStructure structure, final BlockPos pos) {
    return world.getBlockState(pos).getBlock() instanceof StructureBlock
        && DoorStructures.at(world, pos).filter(structure::equals).isPresent();
  }

  private static void relocate(
      final ServerWorld world,
      final DoorStructure structure,
      final BaseDoorBlock block,
      final IntPredicate openRows,
      final boolean powered) {
    final List<BlockPos> target = structure.positionsWith(openRows);
    final Set<BlockPos> kept = Set.copyOf(target);
    for (final BlockPos pos : structure.reservedPositions()) {
      if (!kept.contains(pos) && isOwnedBy(world, structure, pos)) {
        world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
      }
    }
    for (int column = 0; column < structure.width(); column++) {
      for (int row = 0; row < structure.height(); row++) {
        final boolean open = openRows.test(row);
        world.setBlockState(
            structure.cellPos(column, row, open),
            DoorStructurePlacer.stateFor(block, structure, column, row)
                .with(DoorBlock.OPEN, open)
                .with(DoorBlock.POWERED, powered),
            Block.NOTIFY_LISTENERS);
      }
    }
    DoorStructures.attachAt(world, structure, target);
    block.onCellsArranged(world, structure);
  }
}
