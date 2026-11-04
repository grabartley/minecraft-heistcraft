package com.grahambartley.moredoors.structure;

import com.grahambartley.moredoors.animation.DoorTravelTime;
import com.grahambartley.moredoors.animation.MotionClips;
import com.grahambartley.moredoors.block.SlidingDoorBlock;
import com.grahambartley.moredoors.block.entity.SlidingDoorBlockEntity;
import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.door.DoorOperationGates;
import com.grahambartley.moredoors.door.SilentDoors;
import com.grahambartley.moredoors.sound.PanelSoundTrack;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class SlidingDoorToggle {

  public static final int STEP_TICKS = 1;

  private SlidingDoorToggle() {}

  public static boolean setOpen(
      final ServerWorld world,
      final DoorStructure structure,
      final boolean open,
      final Entity opener) {
    final BlockState origin = world.getBlockState(structure.origin());
    if (!(origin.getBlock() instanceof SlidingDoorBlock block)
        || origin.get(DoorBlock.OPEN) == open
        || (open && !DoorOperationGates.shared().allowsOpening(world, structure.origin()))) {
      return false;
    }
    final Optional<SlidingDoorBlockEntity> entity = entityAt(world, structure);
    if (entity.isEmpty() || DoorStructureEdits.inProgress()) {
      return false;
    }
    head(world, structure, entity.get(), open);
    DoorStructureToggle.announce(world, structure, block, open, opener);
    advance(world, structure);
    return true;
  }

  public static void advance(final ServerWorld world, final DoorStructure structure) {
    final Optional<SlidingDoorBlockEntity> found = entityAt(world, structure);
    if (found.isEmpty()) {
      return;
    }
    final SlidingDoorBlockEntity entity = found.get();
    final long now = world.getTime();
    final SlidingPanel panel = SlidingPanel.of(structure);
    final double progress = entity.shownAt(now);
    final double nextProgress = entity.shownAt(now + STEP_TICKS);
    final Map<BlockPos, Integer> covers = new LinkedHashMap<>();
    boolean obstructed = false;
    for (int column = 0; column < structure.width(); column++) {
      for (int row = 0; row < structure.height(); row++) {
        final int cover =
            Math.max(
                panel.cellCover(structure, column, row, progress),
                panel.cellCover(structure, column, row, nextProgress));
        final BlockPos pos = structure.posAt(column, row);
        final BlockState state = world.getBlockState(pos);
        if (!(state.getBlock() instanceof SlidingDoorBlock)
            || state.get(SlidingDoorBlock.COVER) == cover) {
          continue;
        }
        if (cover > state.get(SlidingDoorBlock.COVER)
            && SlidingDoorClearance.isBlocked(
                world, pos, state.with(SlidingDoorBlock.COVER, cover))) {
          obstructed = true;
        } else {
          covers.put(pos, cover);
        }
      }
    }
    if (obstructed && !entity.motion().open()) {
      head(world, structure, entity, true);
      if (world.getBlockState(structure.origin()).getBlock() instanceof SlidingDoorBlock block) {
        DoorStructureToggle.announce(world, structure, block, true, null);
      }
      covers
          .entrySet()
          .removeIf(change -> closesFurther(world, change.getKey(), change.getValue()));
    }
    DoorStructureEdits.run(() -> covers.forEach((pos, cover) -> setCover(world, pos, cover)));
    if (world.getBlockState(structure.origin()).getBlock() instanceof SlidingDoorBlock block) {
      block
          .panelSounds()
          .filter(sounds -> !SilentDoors.isSilent(block))
          .ifPresent(
              sounds -> PanelSoundTrack.play(world, structure, sounds, entity.motion(), now));
    }
    if (!entity.motion().settledAt(now)) {
      world.scheduleBlockTick(
          structure.origin(), world.getBlockState(structure.origin()).getBlock(), STEP_TICKS);
    }
  }

  public static int travelTicks(final DoorStructure structure, final Block block) {
    if (!ServerConfigHolder.current().slidingDoors().slidingDoorsEnabled()) {
      return 0;
    }
    final int panelWidth =
        structure.motion().parts() ? Math.max(1, structure.width() / 2) : structure.width();
    return DoorTravelTime.ticks(MotionClips.of(block), panelWidth, structure.height());
  }

  private static void head(
      final ServerWorld world,
      final DoorStructure structure,
      final SlidingDoorBlockEntity entity,
      final boolean open) {
    entity.setMotion(
        entity
            .motion()
            .toward(
                open,
                world.getTime(),
                travelTicks(structure, world.getBlockState(structure.origin()).getBlock())));
    DoorStructureEdits.run(
        () -> {
          for (final BlockPos pos : structure.positions()) {
            final BlockState state = world.getBlockState(pos);
            if (state.getBlock() instanceof SlidingDoorBlock && state.get(DoorBlock.OPEN) != open) {
              world.setBlockState(pos, state.with(DoorBlock.OPEN, open), Block.NOTIFY_LISTENERS);
            }
          }
        });
  }

  private static boolean closesFurther(
      final ServerWorld world, final BlockPos pos, final int cover) {
    return cover > world.getBlockState(pos).get(SlidingDoorBlock.COVER);
  }

  private static void setCover(final ServerWorld world, final BlockPos pos, final int cover) {
    world.setBlockState(
        pos, world.getBlockState(pos).with(SlidingDoorBlock.COVER, cover), Block.NOTIFY_LISTENERS);
  }

  private static Optional<SlidingDoorBlockEntity> entityAt(
      final ServerWorld world, final DoorStructure structure) {
    return world.getBlockEntity(structure.origin()) instanceof SlidingDoorBlockEntity entity
        ? Optional.of(entity)
        : Optional.empty();
  }
}
