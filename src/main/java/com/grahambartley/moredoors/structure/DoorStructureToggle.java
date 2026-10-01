package com.grahambartley.moredoors.structure;

import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.door.DoorOperationGates;
import com.grahambartley.moredoors.registry.ModBlockTags;
import com.grahambartley.moredoors.sound.SoundCue;
import com.grahambartley.moredoors.sound.SoundPlayer;
import java.util.Set;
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
    return state.getBlock() instanceof DoorBlock && state.get(DoorBlock.OPEN);
  }

  public static boolean hasRoomToSwing(final ServerWorld world, final DoorStructure structure) {
    for (final BlockPos pos : structure.swingOnlyPositions()) {
      if (!world.getBlockState(pos).isReplaceable()) {
        return false;
      }
    }
    return true;
  }

  public static boolean setOpen(
      final ServerWorld world,
      final DoorStructure structure,
      final boolean open,
      final Entity opener) {
    final BlockState origin = world.getBlockState(structure.origin());
    return origin.getBlock() instanceof BaseDoorBlock block
        && block.setStructureOpen(world, structure, open, opener);
  }

  public static boolean swing(
      final ServerWorld world,
      final DoorStructure structure,
      final boolean open,
      final Entity opener) {
    BlockState origin = world.getBlockState(structure.origin());
    if (!(origin.getBlock() instanceof BaseDoorBlock block)
        || origin.get(DoorBlock.OPEN) == open
        || (open && !hasRoomToSwing(world, structure))
        || (open && !DoorOperationGates.shared().allowsOpening(world, structure.origin()))) {
      return false;
    }
    if (!open) {
      reclaimDoorway(world, structure);
      origin = world.getBlockState(structure.origin());
      if (!(origin.getBlock() instanceof BaseDoorBlock)) {
        return false;
      }
      if (origin.get(DoorBlock.OPEN) == open) {
        return true;
      }
    }
    final boolean powered = origin.get(DoorBlock.POWERED);
    if (!DoorStructureEdits.run(() -> relocate(world, structure, block, open, powered))) {
      return false;
    }
    if (open) {
      world.scheduleBlockTick(structure.origin(), block, POWER_RECHECK_TICKS);
    }
    announce(world, structure, block, open, opener);
    return true;
  }

  public static void announce(
      final ServerWorld world,
      final DoorStructure structure,
      final BaseDoorBlock block,
      final boolean open,
      final Entity opener) {
    if (block.getDefaultState().isIn(ModBlockTags.SILENT_DOORS)) {
      return;
    }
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

  private static void reclaimDoorway(final ServerWorld world, final DoorStructure structure) {
    final Set<BlockPos> held = Set.copyOf(structure.openPositions());
    for (final BlockPos pos : structure.positions()) {
      if (!isOpen(world, structure)) {
        return;
      }
      final BlockState standing = world.getBlockState(pos);
      final boolean ours =
          standing.getBlock() instanceof BaseDoorBlock
              && DoorStructures.at(world, pos).filter(structure::equals).isPresent();
      if (!held.contains(pos) && !standing.isReplaceable() && !ours) {
        world.breakBlock(pos, true);
      }
    }
  }

  private static void relocate(
      final ServerWorld world,
      final DoorStructure structure,
      final BaseDoorBlock block,
      final boolean open,
      final boolean powered) {
    final Set<BlockPos> kept = Set.copyOf(structure.positionsWhen(open));
    for (final BlockPos pos : structure.positionsWhen(!open)) {
      if (!kept.contains(pos) && world.getBlockState(pos).isOf(block)) {
        world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
      }
    }
    for (int column = 0; column < structure.width(); column++) {
      for (int row = 0; row < structure.height(); row++) {
        final BlockPos pos = open ? structure.openPosAt(column, row) : structure.posAt(column, row);
        world.setBlockState(
            pos,
            DoorStructurePlacer.stateFor(block, structure, column, row)
                .with(DoorBlock.OPEN, open)
                .with(DoorBlock.POWERED, powered),
            Block.NOTIFY_LISTENERS);
      }
    }
    DoorStructures.attachAt(world, structure, structure.positionsWhen(open));
  }
}
