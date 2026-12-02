package com.grahambartley.heistcraft.vault.kit;

import com.mojang.serialization.MapCodec;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public final class ThermalDrillBlock extends BlockWithEntity {

  public static final MapCodec<ThermalDrillBlock> CODEC = createCodec(ThermalDrillBlock::new);
  public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
  public static final BooleanProperty RUNNING = BooleanProperty.of("running");

  private static final Map<Direction, VoxelShape> SHAPES =
      Map.of(
          Direction.NORTH, Block.createCuboidShape(3.0, 2.0, 0.0, 13.0, 14.0, 15.0),
          Direction.SOUTH, Block.createCuboidShape(3.0, 2.0, 1.0, 13.0, 14.0, 16.0),
          Direction.WEST, Block.createCuboidShape(0.0, 2.0, 3.0, 15.0, 14.0, 13.0),
          Direction.EAST, Block.createCuboidShape(1.0, 2.0, 3.0, 16.0, 14.0, 13.0));

  public ThermalDrillBlock(final Settings settings) {
    super(settings);
    setDefaultState(
        getStateManager().getDefaultState().with(FACING, Direction.NORTH).with(RUNNING, false));
  }

  @Override
  protected MapCodec<ThermalDrillBlock> getCodec() {
    return CODEC;
  }

  @Override
  protected void appendProperties(final StateManager.Builder<Block, BlockState> builder) {
    builder.add(FACING, RUNNING);
  }

  @Override
  protected BlockRenderType getRenderType(final BlockState state) {
    return BlockRenderType.MODEL;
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
  public ItemStack getPickStack(final WorldView world, final BlockPos pos, final BlockState state) {
    return new ItemStack(VaultKit.thermalDrill());
  }

  @Override
  public BlockEntity createBlockEntity(final BlockPos pos, final BlockState state) {
    return new ThermalDrillBlockEntity(pos, state);
  }

  @Override
  public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
      final World world, final BlockState state, final BlockEntityType<T> type) {
    return world.isClient()
        ? null
        : validateTicker(type, VaultKit.drillBlockEntity(), ThermalDrillBlockEntity::tick);
  }

  @Override
  public void randomDisplayTick(
      final BlockState state, final World world, final BlockPos pos, final Random random) {
    if (state.get(RUNNING)) {
      final Direction facing = state.get(FACING);
      world.addParticle(
          ParticleTypes.SMALL_FLAME,
          pos.getX() + 0.5 + facing.getOffsetX() * 0.45,
          pos.getY() + 0.5,
          pos.getZ() + 0.5 + facing.getOffsetZ() * 0.45,
          0.0,
          0.02,
          0.0);
      world.addParticle(
          ParticleTypes.SMOKE,
          pos.getX() + 0.5,
          pos.getY() + 0.9,
          pos.getZ() + 0.5,
          0.0,
          0.03,
          0.0);
    }
  }
}
