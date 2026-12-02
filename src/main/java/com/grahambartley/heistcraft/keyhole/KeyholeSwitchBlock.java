package com.grahambartley.heistcraft.keyhole;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.WallMountedBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.enums.BlockFace;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class KeyholeSwitchBlock extends WallMountedBlock implements BlockEntityProvider {

  public static final BooleanProperty POWERED = Properties.POWERED;
  public static final int FULL_SIGNAL = 15;

  public static final MapCodec<KeyholeSwitchBlock> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      LockMetal.CODEC.fieldOf("metal").forGetter(KeyholeSwitchBlock::metal),
                      createSettingsCodec())
                  .apply(instance, KeyholeSwitchBlock::new));

  private final LockMetal metal;

  public KeyholeSwitchBlock(final LockMetal metal, final Settings settings) {
    super(settings);
    this.metal = metal;
    setDefaultState(
        getStateManager()
            .getDefaultState()
            .with(FACING, Direction.NORTH)
            .with(FACE, BlockFace.WALL)
            .with(POWERED, false));
  }

  public LockMetal metal() {
    return metal;
  }

  @Override
  public MapCodec<? extends KeyholeSwitchBlock> getCodec() {
    return CODEC;
  }

  @Override
  protected void appendProperties(final StateManager.Builder<Block, BlockState> builder) {
    builder.add(FACE, FACING, POWERED);
  }

  @Override
  protected VoxelShape getOutlineShape(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final ShapeContext context) {
    return KeyholeShapes.of(state.get(FACE), state.get(FACING));
  }

  @Override
  protected boolean emitsRedstonePower(final BlockState state) {
    return true;
  }

  @Override
  protected int getWeakRedstonePower(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final Direction direction) {
    return signalling(state) ? FULL_SIGNAL : 0;
  }

  @Override
  protected int getStrongRedstonePower(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final Direction direction) {
    return signalling(state) && getDirection(state) == direction ? FULL_SIGNAL : 0;
  }

  @Override
  protected void scheduledTick(
      final BlockState state, final ServerWorld world, final BlockPos pos, final Random random) {
    KeyholeSignal.tick(world, pos);
  }

  @Override
  protected void onStateReplaced(
      final BlockState state,
      final World world,
      final BlockPos pos,
      final BlockState newState,
      final boolean moved) {
    final boolean removed = !newState.isOf(this);
    final boolean wasPowered = state.get(POWERED);
    super.onStateReplaced(state, world, pos, newState, moved);
    if (removed && !moved && wasPowered) {
      updateNeighbors(state, world, pos);
    }
  }

  public void updateNeighbors(final BlockState state, final World world, final BlockPos pos) {
    world.updateNeighborsAlways(pos, this);
    world.updateNeighborsAlways(pos.offset(getDirection(state).getOpposite()), this);
  }

  @Override
  public BlockEntity createBlockEntity(final BlockPos pos, final BlockState state) {
    return new KeyholeSwitchBlockEntity(pos, state);
  }

  private static boolean signalling(final BlockState state) {
    return state.get(POWERED) && ServerConfigHolder.current().switches().keyholesEnabled();
  }
}
