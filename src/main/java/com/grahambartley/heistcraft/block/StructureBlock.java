package com.grahambartley.heistcraft.block;

import com.grahambartley.heistcraft.structure.DoorStructure;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public interface StructureBlock {

  BlockState closedCell(DoorStructure structure, int column, int row);

  void onStructurePlaced(ServerWorld world, DoorStructure structure);

  void onCellsArranged(ServerWorld world, DoorStructure structure);

  void onHeading(ServerWorld world, DoorStructure structure, boolean open);

  boolean setStructureOpen(ServerWorld world, DoorStructure structure, boolean open, Entity opener);

  ItemStack droppedStack(BlockView world, BlockPos pos, BlockState state);

  BlockSetType getBlockSetType();

  boolean soundsItsOwnMovement();
}
