package com.grahambartley.heistcraft.vault.alarm;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.world.VaultFixtureBlock;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

public final class BellPullBlock extends Block implements VaultFixtureBlock {

  public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
  public static final BooleanProperty CUT = BooleanProperty.of("cut");

  private static final Map<Direction, VoxelShape> SHAPES =
      Map.of(
          Direction.NORTH, createCuboidShape(4.0, 0.0, 12.5, 12.0, 16.0, 16.0),
          Direction.SOUTH, createCuboidShape(4.0, 0.0, 0.0, 12.0, 16.0, 3.5),
          Direction.WEST, createCuboidShape(12.5, 0.0, 4.0, 16.0, 16.0, 12.0),
          Direction.EAST, createCuboidShape(0.0, 0.0, 4.0, 3.5, 16.0, 12.0));

  public BellPullBlock(final Settings settings) {
    super(settings);
    setDefaultState(getDefaultState().with(FACING, Direction.NORTH).with(CUT, false));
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
    builder.add(FACING, CUT);
  }

  @Override
  public VaultFixture fixture() {
    return VaultFixture.BELL_PULL;
  }
}
