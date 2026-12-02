package com.grahambartley.heistcraft.door;

import com.grahambartley.heistcraft.mixin.TrapdoorFlip;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructureRedstone;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import com.grahambartley.heistcraft.structure.DoorStructures;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class DoorPowerSettling {

  private DoorPowerSettling() {}

  public static void settle(final ServerWorld world, final BlockPos anchor) {
    final Optional<DoorStructure> structure = DoorStructures.at(world, anchor);
    if (structure.isPresent()) {
      settleStructure(world, structure.get());
      return;
    }
    final BlockState state = world.getBlockState(anchor);
    if (state.getBlock() instanceof DoorBlock door
        && !state.get(DoorBlock.OPEN)
        && isPowered(world, anchor)) {
      door.setOpen(null, world, state, anchor, true);
    }
    if (state.getBlock() instanceof TrapdoorBlock
        && !state.get(TrapdoorBlock.OPEN)
        && world.isReceivingRedstonePower(anchor)) {
      ((TrapdoorFlip) state.getBlock()).heistCraft$flip(state, world, anchor, null);
    }
  }

  private static void settleStructure(final ServerWorld world, final DoorStructure structure) {
    if (!DoorStructureToggle.isOpen(world, structure)
        && DoorStructureRedstone.isAnyPartPowered(world, structure)) {
      DoorStructureToggle.setOpen(world, structure, true, null);
    }
  }

  private static boolean isPowered(final ServerWorld world, final BlockPos anchor) {
    return world.isReceivingRedstonePower(anchor) || world.isReceivingRedstonePower(anchor.up());
  }
}
