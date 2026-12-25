package com.grahambartley.heistcraft.structure;

import com.grahambartley.heistcraft.block.BaseDoorBlock;
import com.grahambartley.heistcraft.block.StructureBlock;
import com.grahambartley.heistcraft.door.SilentDoors;
import com.grahambartley.heistcraft.frame.RefusalFeedback;
import com.grahambartley.heistcraft.frame.RefusalReason;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import java.util.Set;
import java.util.function.IntPredicate;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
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

  public static void tellIfNoRoomToSwing(
      final ServerWorld world, final DoorStructure structure, final Entity opener) {
    if (!isOpen(world, structure)
        && !reportsItsOwnRefusals(world, structure)
        && !hasRoomToSwing(world, structure)) {
      tellNoRoomToSwing(opener);
    }
  }

  private static boolean reportsItsOwnRefusals(
      final ServerWorld world, final DoorStructure structure) {
    return world.getBlockState(structure.origin()).getBlock() instanceof BaseDoorBlock door
        && door.reportsItsOwnRefusals();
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

  public static boolean isRowOpen(
      final ServerWorld world, final DoorStructure structure, final int row) {
    final BlockState hinge = world.getBlockState(structure.posAt(0, row));
    return hinge.getBlock() instanceof StructureBlock && hinge.get(DoorBlock.OPEN);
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
      final BlockSetType sounds = block.doorSounds();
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

  public static void reclaimDoorway(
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
}
