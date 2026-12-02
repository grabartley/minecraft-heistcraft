package com.grahambartley.heistcraft.vault.alarm;

import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

public final class BellRopeBlock extends Block {

  public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;

  private static final Map<Direction, VoxelShape> SHAPES =
      Map.of(
          Direction.NORTH, createCuboidShape(7.0, 0.0, 13.0, 9.0, 16.0, 16.0),
          Direction.SOUTH, createCuboidShape(7.0, 0.0, 0.0, 9.0, 16.0, 3.0),
          Direction.WEST, createCuboidShape(13.0, 0.0, 7.0, 16.0, 16.0, 9.0),
          Direction.EAST, createCuboidShape(0.0, 0.0, 7.0, 3.0, 16.0, 9.0));

  public BellRopeBlock(final Settings settings) {
    super(settings);
    setDefaultState(getDefaultState().with(FACING, Direction.NORTH));
  }

  @Override
  protected VoxelShape getOutlineShape(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final ShapeContext context) {
    return SHAPES.get(state.get(FACING));
  }

  @Override
  protected void appendProperties(final StateManager.Builder<Block, BlockState> builder) {
    builder.add(FACING);
  }
}
