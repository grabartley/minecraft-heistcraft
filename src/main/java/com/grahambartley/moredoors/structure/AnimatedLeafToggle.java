package com.grahambartley.moredoors.structure;

import com.grahambartley.moredoors.block.AnimatedLeafDoor;
import com.grahambartley.moredoors.block.entity.MovingDoorBlockEntity;
import com.grahambartley.moredoors.door.DoorOperationGates;
import com.grahambartley.moredoors.door.SilentDoors;
import com.grahambartley.moredoors.frame.RefusalFeedback;
import com.grahambartley.moredoors.frame.RefusalReason;
import com.grahambartley.moredoors.sound.SoundCue;
import com.grahambartley.moredoors.sound.SoundPlayer;
import com.grahambartley.moredoors.sound.TravelChange;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class AnimatedLeafToggle {

  public static final int STEP_TICKS = 1;

  private AnimatedLeafToggle() {}

  public static boolean setOpen(
      final ServerWorld world,
      final DoorStructure structure,
      final boolean open,
      final Entity opener) {
    final BlockState origin = world.getBlockState(structure.origin());
    final Optional<MovingDoorBlockEntity> found = entityAt(world, structure);
    if (!(origin.getBlock() instanceof AnimatedLeafDoor leaf)
        || found.isEmpty()
        || found.get().motion().open() == open
        || DoorStructureEdits.inProgress()
        || (leaf.isHeldByItsLock(open)
            && !DoorOperationGates.shared().allowsOpening(world, structure.origin()))) {
      return false;
    }
    final MovingDoorBlockEntity entity = found.get();
    final boolean reversing = !entity.motion().settledAt(world.getTime());
    final Optional<RefusalReason> refusal =
        reversing ? Optional.empty() : leaf.refusalToHeadFor(world, structure, open);
    if (refusal.isPresent()) {
      RefusalFeedback.give(opener, refusal.get());
      return false;
    }
    entity.setMotion(
        entity.motion().toward(open, world.getTime(), leaf.swingTicksIn(world, structure, open)));
    final boolean powered = origin.get(DoorBlock.POWERED);
    DoorStructureEdits.run(() -> spread(world, structure, leaf, open, powered));
    DoorStructureToggle.announce(world, structure, leaf, open, opener);
    world.scheduleBlockTick(structure.origin(), origin.getBlock(), STEP_TICKS);
    return true;
  }

  public static boolean settle(final ServerWorld world, final DoorStructure structure) {
    final Optional<MovingDoorBlockEntity> found = entityAt(world, structure);
    final BlockState origin = world.getBlockState(structure.origin());
    final Block block = origin.getBlock();
    if (found.isEmpty()
        || !(block instanceof AnimatedLeafDoor leaf)
        || !origin.get(AnimatedLeafDoor.MOVING)) {
      return true;
    }
    final SlideMotion motion = found.get().motion();
    if (!motion.settledAt(world.getTime())) {
      if (!SilentDoors.isSilent(block)) {
        playTravel(world, structure, leaf, motion);
      }
      world.scheduleBlockTick(structure.origin(), block, STEP_TICKS);
      return false;
    }
    final boolean open = found.get().motion().open();
    DoorStructureEdits.run(() -> rest(world, structure, block, leaf, open));
    if (!SilentDoors.isSilent(block)) {
      stop(world, structure, leaf.travelAll());
      leaf.landing(open)
          .ifPresent(cue -> SoundPlayer.shared().atBlock(world, structure.origin(), cue));
    }
    return true;
  }

  private static void playTravel(
      final ServerWorld world,
      final DoorStructure structure,
      final AnimatedLeafDoor leaf,
      final SlideMotion motion) {
    final long now = world.getTime();
    final double progress = motion.progressAt(now);
    final TravelChange change = leaf.travelBetween(motion.progressAt(now - STEP_TICKS), progress);
    stop(world, structure, change.ended());
    final boolean onTheBeat =
        leaf.travelEveryTicks() > 0 && (now - motion.startTick()) % leaf.travelEveryTicks() == 0;
    change
        .began()
        .or(() -> onTheBeat ? leaf.travelAt(progress) : Optional.empty())
        .ifPresent(cue -> SoundPlayer.shared().atBlock(world, structure.origin(), cue));
  }

  private static void stop(
      final ServerWorld world, final DoorStructure structure, final List<SoundCue> cues) {
    cues.forEach(cue -> SoundPlayer.shared().stopAtBlock(world, structure.origin(), cue));
  }

  private static void rest(
      final ServerWorld world,
      final DoorStructure structure,
      final Block block,
      final AnimatedLeafDoor leaf,
      final boolean open) {
    final List<BlockPos> kept = structure.positionsWhen(open);
    for (final BlockPos pos : structure.reservedPositions()) {
      if (!kept.contains(pos) && DoorStructureToggle.isOwnedBy(world, structure, pos)) {
        world.setBlockState(pos, world.getFluidState(pos).getBlockState(), Block.NOTIFY_LISTENERS);
      }
    }
    for (final BlockPos pos : kept) {
      final BlockState cell = world.getBlockState(pos);
      if (cell.isOf(block) && cell.get(AnimatedLeafDoor.MOVING)) {
        world.setBlockState(pos, cell.with(AnimatedLeafDoor.MOVING, false), Block.NOTIFY_LISTENERS);
      }
    }
    DoorStructures.attachAt(world, structure, kept);
    leaf.onCellsArranged(world, structure);
  }

  private static void spread(
      final ServerWorld world,
      final DoorStructure structure,
      final AnimatedLeafDoor leaf,
      final boolean open,
      final boolean powered) {
    for (int column = 0; column < structure.width(); column++) {
      for (int row = 0; row < structure.height(); row++) {
        final BlockState cell =
            leaf.closedCell(structure, column, row).with(DoorBlock.POWERED, powered);
        final BlockPos closed = structure.posAt(column, row);
        final BlockPos swung = structure.openPosAt(column, row);
        place(
            world,
            leaf,
            closed,
            structure.keepsClosedCell(column, row)
                ? cell.with(DoorBlock.OPEN, open).with(AnimatedLeafDoor.MOVING, true)
                : cell.with(DoorBlock.OPEN, false));
        if (!swung.equals(closed)) {
          place(world, leaf, swung, leaf.swungCell(cell));
        }
      }
    }
    DoorStructures.attachAt(world, structure, structure.reservedPositions());
  }

  private static void place(
      final ServerWorld world,
      final AnimatedLeafDoor leaf,
      final BlockPos pos,
      final BlockState cell) {
    world.setBlockState(pos, leaf.placedAt(world, pos, cell), Block.NOTIFY_LISTENERS);
  }

  private static Optional<MovingDoorBlockEntity> entityAt(
      final ServerWorld world, final DoorStructure structure) {
    return world.getBlockEntity(structure.origin()) instanceof MovingDoorBlockEntity entity
        ? Optional.of(entity)
        : Optional.empty();
  }
}
