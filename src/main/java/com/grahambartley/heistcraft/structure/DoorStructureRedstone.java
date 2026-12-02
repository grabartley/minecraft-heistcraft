package com.grahambartley.heistcraft.structure;

import com.grahambartley.heistcraft.block.StructureBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class DoorStructureRedstone {

  private DoorStructureRedstone() {}

  public static boolean isAnyPartPowered(final ServerWorld world, final DoorStructure structure) {
    for (final BlockPos pos : structure.reservedPositions()) {
      if (world.isReceivingRedstonePower(pos)) {
        return true;
      }
    }
    return false;
  }

  public static void applyPower(final ServerWorld world, final DoorStructure structure) {
    if (DoorStructureEdits.inProgress()) {
      return;
    }
    final boolean recorded = isRecordedPowered(world, structure);
    final boolean powered = isAnyPartPowered(world, structure);
    if (recorded == powered) {
      return;
    }
    if (powered
        && !DoorStructureToggle.isOpen(world, structure)
        && !DoorStructureToggle.hasRoomToSwing(world, structure)) {
      return;
    }
    for (final BlockPos pos :
        structure.positionsWith(row -> DoorStructureToggle.isRowOpen(world, structure, row))) {
      final BlockState state = world.getBlockState(pos);
      if (state.getBlock() instanceof StructureBlock && state.get(DoorBlock.POWERED) != powered) {
        world.setBlockState(pos, state.with(DoorBlock.POWERED, powered), Block.NOTIFY_LISTENERS);
      }
    }
    DoorStructureToggle.setOpen(world, structure, powered, null);
  }

  public static boolean isRecordedPowered(final ServerWorld world, final DoorStructure structure) {
    final BlockState state = world.getBlockState(structure.origin());
    return state.getBlock() instanceof StructureBlock && state.get(DoorBlock.POWERED);
  }
}
