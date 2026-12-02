package com.grahambartley.heistcraft.vault.decor;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

public final class VaultDecorBlock extends Block {

  public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;

  private final Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);

  public VaultDecorBlock(final Settings settings, final double[] northBox) {
    super(settings);
    setDefaultState(getDefaultState().with(FACING, Direction.NORTH));
    for (final Direction facing : Direction.Type.HORIZONTAL) {
      shapes.put(facing, turned(northBox, facing));
    }
  }

  static VoxelShape turned(final double[] box, final Direction facing) {
    double[] at = box;
    for (int turn = 0; turn < (facing.getHorizontal() + 2) % 4; turn++) {
      at = new double[] {16 - at[5], at[1], at[0], 16 - at[2], at[4], at[3]};
    }
    return createCuboidShape(at[0], at[1], at[2], at[3], at[4], at[5]);
  }

  @Override
  protected VoxelShape getOutlineShape(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final ShapeContext context) {
    return shapes.get(state.get(FACING));
  }

  @Override
  public BlockState getPlacementState(final ItemPlacementContext context) {
    return getDefaultState().with(FACING, context.getHorizontalPlayerFacing().getOpposite());
  }

  @Override
  protected void appendProperties(final StateManager.Builder<Block, BlockState> builder) {
    builder.add(FACING);
  }
}
