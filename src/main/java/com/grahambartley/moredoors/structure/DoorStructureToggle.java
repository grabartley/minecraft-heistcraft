package com.grahambartley.moredoors.structure;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.event.GameEvent;

public final class DoorStructureToggle {

  private DoorStructureToggle() {}

  public static boolean isOpen(final ServerWorld world, final DoorStructure structure) {
    final BlockState state = world.getBlockState(structure.origin());
    return state.getBlock() instanceof DoorBlock && state.get(DoorBlock.OPEN);
  }

  public static boolean setOpen(
      final ServerWorld world,
      final DoorStructure structure,
      final boolean open,
      final Entity opener) {
    if (isOpen(world, structure) == open) {
      return false;
    }
    BlockSetType sounds = null;
    for (final BlockPos pos : structure.positions()) {
      final BlockState state = world.getBlockState(pos);
      if (!(state.getBlock() instanceof DoorBlock door)) {
        continue;
      }
      sounds = door.getBlockSetType();
      if (state.get(DoorBlock.OPEN) != open) {
        world.setBlockState(pos, state.with(DoorBlock.OPEN, open), Block.NOTIFY_LISTENERS);
      }
    }
    if (sounds == null) {
      return false;
    }
    world.playSound(
        null,
        structure.origin(),
        open ? sounds.doorOpen() : sounds.doorClose(),
        SoundCategory.BLOCKS,
        1.0f,
        world.getRandom().nextFloat() * 0.1f + 0.9f);
    world.emitGameEvent(
        opener, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, structure.origin());
    return true;
  }
}
