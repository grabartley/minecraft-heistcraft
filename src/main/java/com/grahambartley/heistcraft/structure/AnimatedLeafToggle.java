package com.grahambartley.heistcraft.structure;

import com.grahambartley.heistcraft.block.AnimatedLeafDoor;
import com.grahambartley.heistcraft.block.entity.MovingDoorBlockEntity;
import com.grahambartley.heistcraft.door.DoorOperationGates;
import com.grahambartley.heistcraft.door.SilentDoors;
import com.grahambartley.heistcraft.frame.RefusalFeedback;
import com.grahambartley.heistcraft.frame.RefusalReason;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.sound.TravelChange;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;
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
    return arrange(world, structure, band -> open, opener);
  }

  public static boolean arrange(
      final ServerWorld world,
      final DoorStructure structure,
      final IntPredicate opensBand,
      final Entity opener) {
    final BlockState origin = world.getBlockState(structure.origin());
    final Optional<MovingDoorBlockEntity> found = entityAt(world, structure);
    if (!(origin.getBlock() instanceof AnimatedLeafDoor leaf)
        || found.isEmpty()
        || DoorStructureEdits.inProgress()) {
      return false;
    }
    final MovingDoorBlockEntity entity = found.get();
    final List<LeafBand> bands = leaf.bands(structure);
    final List<Integer> moving = new ArrayList<>();
    for (int band = 0; band < bands.size(); band++) {
      if (entity.motion(band).open() != opensBand.test(band)) {
        moving.add(band);
      }
    }
    if (moving.isEmpty()) {
      return false;
    }
    final boolean opening = moving.stream().anyMatch(opensBand::test);
    if (leaf.isHeldByItsLock(opening)
        && !DoorOperationGates.shared().allowsOpening(world, structure.origin())) {
      return false;
    }
    final boolean reversing =
        moving.stream().anyMatch(band -> !entity.motion(band).settledAt(world.getTime()));
    final Optional<RefusalReason> refusal =
        reversing ? Optional.empty() : leaf.refusalToHeadFor(world, structure, opening);
    if (refusal.isPresent()) {
      RefusalFeedback.give(opener, refusal.get());
      return false;
    }
    for (final int band : moving) {
      entity.setMotion(
          band,
          entity
              .motion(band)
              .toward(
                  opensBand.test(band),
                  world.getTime(),
                  leaf.swingTicksIn(world, structure, bands.get(band))));
    }
    final boolean powered = origin.get(DoorBlock.POWERED);
    final IntPredicate openRows =
        row -> {
          final int band = LeafBand.indexOf(bands, row);
          return moving.contains(band) ? opensBand.test(band) : entity.motion(band).open();
        };
    DoorStructureToggle.reclaimDoorway(world, structure, openRows);
    DoorStructureEdits.run(
        () ->
            moving.forEach(
                band ->
                    spread(
                        world, structure, leaf, bands.get(band), opensBand.test(band), powered)));
    DoorStructureToggle.announce(world, structure, leaf, opening, opener);
    world.scheduleBlockTick(structure.origin(), origin.getBlock(), STEP_TICKS);
    return true;
  }

  public static boolean settle(final ServerWorld world, final DoorStructure structure) {
    final Optional<MovingDoorBlockEntity> found = entityAt(world, structure);
    final Block block = world.getBlockState(structure.origin()).getBlock();
    if (found.isEmpty()
        || !(block instanceof AnimatedLeafDoor leaf)
        || !isAnyCellMoving(world, structure)) {
      return true;
    }
    final MovingDoorBlockEntity entity = found.get();
    final List<LeafBand> bands = leaf.bands(structure);
    final long now = world.getTime();
    final Optional<SlideMotion> travelling =
        IntStream.range(0, bands.size())
            .mapToObj(entity::motion)
            .filter(motion -> !motion.settledAt(now))
            .findFirst();
    if (travelling.isPresent()) {
      if (!SilentDoors.isSilent(block)) {
        playTravel(world, structure, leaf, travelling.get());
      }
      world.scheduleBlockTick(structure.origin(), block, STEP_TICKS);
      return false;
    }
    final IntPredicate openRows = row -> entity.motion(LeafBand.indexOf(bands, row)).open();
    DoorStructureEdits.run(() -> rest(world, structure, block, leaf, openRows));
    if (!SilentDoors.isSilent(block)) {
      stop(world, structure, leaf.travelAll());
      leaf.landing(entity.motion().open())
          .ifPresent(cue -> SoundPlayer.shared().atBlock(world, structure.origin(), cue));
    }
    return true;
  }

  private static boolean isAnyCellMoving(final ServerWorld world, final DoorStructure structure) {
    return structure.reservedPositions().stream()
        .map(world::getBlockState)
        .anyMatch(
            state -> state.contains(AnimatedLeafDoor.MOVING) && state.get(AnimatedLeafDoor.MOVING));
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
      final IntPredicate openRows) {
    final List<BlockPos> kept = structure.positionsWith(openRows);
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
      final LeafBand band,
      final boolean open,
      final boolean powered) {
    for (int column = 0; column < structure.width(); column++) {
      for (int row = band.firstRow(); row < band.firstRow() + band.rows(); row++) {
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
    leaf.onCellsArranged(world, structure);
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
