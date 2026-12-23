package com.grahambartley.heistcraft.plan.board;

import com.grahambartley.heistcraft.plan.Blueprints;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class PlanBoardBlock extends HorizontalFacingBlock implements BlockEntityProvider {

  public static final MapCodec<PlanBoardBlock> CODEC = createCodec(PlanBoardBlock::new);
  public static final BooleanProperty PLANNED = BooleanProperty.of("planned");

  private static final VoxelShape NORTH = createCuboidShape(0, 0, 4, 16, 16, 15);
  private static final VoxelShape SOUTH = createCuboidShape(0, 0, 1, 16, 16, 12);
  private static final VoxelShape EAST = createCuboidShape(1, 0, 0, 12, 16, 16);
  private static final VoxelShape WEST = createCuboidShape(4, 0, 0, 15, 16, 16);

  public PlanBoardBlock(final Settings settings) {
    super(settings);
    setDefaultState(
        getStateManager().getDefaultState().with(FACING, Direction.NORTH).with(PLANNED, false));
  }

  @Override
  protected MapCodec<? extends PlanBoardBlock> getCodec() {
    return CODEC;
  }

  @Override
  protected void appendProperties(final StateManager.Builder<Block, BlockState> builder) {
    builder.add(FACING, PLANNED);
  }

  @Override
  public BlockState getPlacementState(final ItemPlacementContext context) {
    return getDefaultState().with(FACING, context.getHorizontalPlayerFacing().getOpposite());
  }

  @Override
  public BlockEntity createBlockEntity(final BlockPos pos, final BlockState state) {
    return new PlanBoardBlockEntity(pos, state);
  }

  @Override
  protected VoxelShape getOutlineShape(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final ShapeContext context) {
    return switch (state.get(FACING)) {
      case SOUTH -> SOUTH;
      case EAST -> EAST;
      case WEST -> WEST;
      default -> NORTH;
    };
  }

  @Override
  protected ItemActionResult onUseWithItem(
      final ItemStack stack,
      final BlockState state,
      final World world,
      final BlockPos pos,
      final PlayerEntity player,
      final Hand hand,
      final BlockHitResult hit) {
    if (state.get(PLANNED) || !stack.isOf(Blueprints.blueprint())) {
      return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
    if (player instanceof ServerPlayerEntity pinner
        && world.getBlockEntity(pos) instanceof PlanBoardBlockEntity board) {
      PlanDesk.pin(pinner, board, stack);
    }
    return ItemActionResult.success(world.isClient());
  }

  @Override
  protected ActionResult onUse(
      final BlockState state,
      final World world,
      final BlockPos pos,
      final PlayerEntity player,
      final BlockHitResult hit) {
    if (player instanceof ServerPlayerEntity user
        && world.getBlockEntity(pos) instanceof PlanBoardBlockEntity board) {
      final ItemStack offHand = user.getOffHandStack();
      if (!state.get(PLANNED) && offHand.isOf(Blueprints.blueprint())) {
        PlanDesk.pin(user, board, offHand);
      } else if (user.isSneaking()) {
        PlanDesk.takeBack(user, board);
      } else {
        PlanDesk.open(user, board);
      }
    }
    return ActionResult.success(world.isClient());
  }

  @Override
  protected void onStateReplaced(
      final BlockState state,
      final World world,
      final BlockPos pos,
      final BlockState newState,
      final boolean moved) {
    if (!state.isOf(newState.getBlock())
        && world.getBlockEntity(pos) instanceof PlanBoardBlockEntity board) {
      ItemScatterer.spawn(world, pos.getX(), pos.getY(), pos.getZ(), board.unpin());
    }
    super.onStateReplaced(state, world, pos, newState, moved);
  }
}
