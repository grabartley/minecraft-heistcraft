package com.grahambartley.heistcraft.vault.alarm;

import com.grahambartley.heistcraft.jam.RedstoneJams;
import com.grahambartley.heistcraft.sound.ModSounds;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.world.VaultFixtureBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;

public final class VaultShutterBlock extends HorizontalFacingBlock implements VaultFixtureBlock {

  public static final MapCodec<VaultShutterBlock> CODEC = createCodec(VaultShutterBlock::new);
  public static final BooleanProperty SHUT = BooleanProperty.of("shut");
  public static final BooleanProperty LOWERED = BooleanProperty.of("lowered");

  private static final VoxelShape ACROSS_X = Block.createCuboidShape(0, 0, 6.5, 16, 16, 9.5);
  private static final VoxelShape ACROSS_Z = Block.createCuboidShape(6.5, 0, 0, 9.5, 16, 16);
  private static final float FALL_PITCH = 0.7f;

  public VaultShutterBlock(final Settings settings) {
    super(settings);
    setDefaultState(
        getDefaultState().with(FACING, Direction.NORTH).with(SHUT, false).with(LOWERED, false));
  }

  @Override
  protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
    return CODEC;
  }

  @Override
  protected void appendProperties(final StateManager.Builder<Block, BlockState> builder) {
    builder.add(FACING, SHUT, LOWERED);
  }

  @Override
  public VaultFixture fixture() {
    return VaultFixture.SHUTTER;
  }

  @Override
  protected void scheduledTick(
      final BlockState state, final ServerWorld world, final BlockPos pos, final Random random) {
    final long jammedFor = RedstoneJams.ticksLeft(world, pos);
    if (jammedFor > 0L) {
      world.scheduleBlockTick(pos, this, (int) jammedFor);
      return;
    }
    final boolean shut = state.get(SHUT);
    if (state.get(LOWERED) != shut) {
      world.setBlockState(pos, state.with(LOWERED, shut));
      SoundPlayer.shared()
          .atBlock(
              world,
              pos,
              SoundCue.block(
                  shut ? ModSounds.shutterShut() : ModSounds.shutterStow(), 1.0f, FALL_PITCH));
    }
  }

  private static VoxelShape paneOf(final BlockState state) {
    return state.get(FACING).getAxis() == Direction.Axis.X ? ACROSS_Z : ACROSS_X;
  }

  @Override
  protected VoxelShape getOutlineShape(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final ShapeContext context) {
    return state.get(LOWERED) ? paneOf(state) : VoxelShapes.empty();
  }

  @Override
  protected VoxelShape getCollisionShape(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final ShapeContext context) {
    return state.get(LOWERED) ? paneOf(state) : VoxelShapes.empty();
  }

  @Override
  protected boolean canPathfindThrough(final BlockState state, final NavigationType type) {
    return !state.get(LOWERED);
  }
}
