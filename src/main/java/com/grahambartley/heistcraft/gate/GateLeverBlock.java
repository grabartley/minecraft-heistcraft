package com.grahambartley.heistcraft.gate;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.WallMountedBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.enums.BlockFace;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class GateLeverBlock extends WallMountedBlock implements BlockEntityProvider {

  public static final BooleanProperty RAISED = BooleanProperty.of("raised");

  public static final MapCodec<GateLeverBlock> CODEC = createCodec(GateLeverBlock::new);

  public GateLeverBlock(final Settings settings) {
    super(settings);
    setDefaultState(
        getStateManager()
            .getDefaultState()
            .with(FACING, Direction.NORTH)
            .with(FACE, BlockFace.WALL)
            .with(RAISED, false));
  }

  @Override
  public MapCodec<? extends GateLeverBlock> getCodec() {
    return CODEC;
  }

  @Override
  protected void appendProperties(final StateManager.Builder<Block, BlockState> builder) {
    builder.add(FACE, FACING, RAISED);
  }

  @Override
  protected VoxelShape getOutlineShape(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final ShapeContext context) {
    return GateLeverShapes.of(state.get(FACE), state.get(FACING));
  }

  @Override
  protected boolean canPlaceAt(final BlockState state, final WorldView world, final BlockPos pos) {
    return state.get(FACE) != BlockFace.CEILING && super.canPlaceAt(state, world, pos);
  }

  @Override
  protected ActionResult onUse(
      final BlockState state,
      final World world,
      final BlockPos pos,
      final PlayerEntity player,
      final BlockHitResult hit) {
    if (world instanceof ServerWorld server) {
      GateLeverPulling.pull(server, pos, player);
      return ActionResult.CONSUME;
    }
    return ActionResult.SUCCESS;
  }

  @Override
  protected void onStateReplaced(
      final BlockState state,
      final World world,
      final BlockPos pos,
      final BlockState newState,
      final boolean moved) {
    if (!newState.isOf(this) && world instanceof ServerWorld server) {
      GateLeverStates.forget(server, pos);
    }
    super.onStateReplaced(state, world, pos, newState, moved);
  }

  @Override
  public BlockEntity createBlockEntity(final BlockPos pos, final BlockState state) {
    return new GateLeverBlockEntity(pos, state);
  }
}
