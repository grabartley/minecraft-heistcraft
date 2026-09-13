package com.grahambartley.moredoors.structure;

import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class DoorStructureDismantler {

  private static final DoorStructureDismantler SHARED = new DoorStructureDismantler();

  private boolean dismantling;

  public static DoorStructureDismantler shared() {
    return SHARED;
  }

  public boolean isDismantling() {
    return dismantling;
  }

  public void dismantleFrom(
      final ServerWorld world, final BlockPos pos, final DoorStructureLink link) {
    if (dismantling) {
      return;
    }
    final Optional<DoorStructure> structure =
        DoorStructures.resolve(DoorStructures.store(world), pos).or(() -> structureOf(world, link));
    structure.ifPresent(found -> dismantle(world, found, true));
  }

  public void dismantle(
      final ServerWorld world, final DoorStructure structure, final boolean dropItem) {
    if (dismantling) {
      return;
    }
    dismantling = true;
    try {
      final ItemStack drop = dropItem ? oneDoorItem(world, structure) : ItemStack.EMPTY;
      DoorStructures.detach(world, structure);
      for (final BlockPos pos : structure.reservedPositions()) {
        if (world.getBlockState(pos).getBlock() instanceof net.minecraft.block.DoorBlock) {
          world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
        }
      }
      if (!drop.isEmpty()) {
        Block.dropStack(world, structure.origin(), drop);
      }
    } finally {
      dismantling = false;
    }
  }

  private static Optional<DoorStructure> structureOf(
      final ServerWorld world, final DoorStructureLink link) {
    return switch (link) {
      case DoorStructureLink.Controller controller -> Optional.of(controller.structure());
      case DoorStructureLink.Member member ->
          DoorStructures.resolve(DoorStructures.store(world), member.controller());
    };
  }

  private static ItemStack oneDoorItem(final ServerWorld world, final DoorStructure structure) {
    for (final BlockPos pos : structure.reservedPositions()) {
      final BlockState state = world.getBlockState(pos);
      if (state.getBlock() instanceof net.minecraft.block.DoorBlock) {
        return new ItemStack(state.getBlock().asItem());
      }
    }
    return ItemStack.EMPTY;
  }
}
