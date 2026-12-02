package com.grahambartley.heistcraft.fence;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

public final class FenceLedgerBlock extends Block {

  private static final VoxelShape SHAPE = createCuboidShape(0.0, 0.0, 0.0, 16.0, 13.0, 16.0);

  public FenceLedgerBlock(final Settings settings) {
    super(settings);
  }

  @Override
  protected VoxelShape getOutlineShape(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final ShapeContext context) {
    return SHAPE;
  }
}
