package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.roll.InteriorRoll;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.world.VaultFixtureBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public final class DepositBoxBlock extends BlockWithEntity implements VaultFixtureBlock {

  public static final MapCodec<DepositBoxBlock> CODEC = createCodec(DepositBoxBlock::new);
  public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;
  public static final EnumProperty<DepositBoxKind> KIND =
      EnumProperty.of("kind", DepositBoxKind.class);
  public static final BooleanProperty OPEN = Properties.OPEN;
  public static final EnumProperty<BoxLock> LOCK = EnumProperty.of("lock", BoxLock.class);

  private static final VoxelShape SHAPE =
      Block.createCuboidShape(0.25, 0.0, 0.25, 15.75, 11.25, 15.75);
  private static final VoxelShape PRIZE_CHEST_SHAPE =
      Block.createCuboidShape(0.25, 0.0, 0.25, 15.75, 12.6, 15.75);

  public DepositBoxBlock(final Settings settings) {
    super(settings);
    setDefaultState(
        getStateManager()
            .getDefaultState()
            .with(FACING, Direction.NORTH)
            .with(KIND, DepositBoxKind.ORDINARY)
            .with(OPEN, false)
            .with(LOCK, BoxLock.NONE));
  }

  @Override
  protected MapCodec<? extends BlockWithEntity> getCodec() {
    return CODEC;
  }

  @Override
  protected void appendProperties(final StateManager.Builder<Block, BlockState> builder) {
    builder.add(FACING, KIND, OPEN, LOCK);
  }

  @Override
  public BlockState getPlacementState(final ItemPlacementContext context) {
    return getDefaultState().with(FACING, context.getHorizontalPlayerFacing().getOpposite());
  }

  @Override
  protected BlockState rotate(final BlockState state, final BlockRotation rotation) {
    return state.with(FACING, rotation.rotate(state.get(FACING)));
  }

  @Override
  protected BlockState mirror(final BlockState state, final BlockMirror mirror) {
    return state.rotate(mirror.getRotation(state.get(FACING)));
  }

  @Override
  public VaultFixture fixture() {
    return VaultFixture.DEPOSIT_BOX;
  }

  @Override
  public VaultFixture fixture(final BlockState state) {
    return state.get(KIND).fixture();
  }

  @Override
  public void found(
      final ServerWorld world, final VaultSite site, final BlockPos pos, final BlockState state) {
    final BoxLock lock =
        BoxPicking.locksApply()
            ? BoxLockRules.roll(
                state.get(KIND),
                VaultTypes.of(world, site.type()),
                Random.create(
                    InteriorRoll.seed(world.getSeed(), site.key(), site.runs()) ^ pos.asLong()))
            : BoxLock.NONE;
    world.setBlockState(pos, state.with(LOCK, lock), Block.NOTIFY_LISTENERS);
  }

  @Override
  public BlockEntity createBlockEntity(final BlockPos pos, final BlockState state) {
    return new DepositBoxBlockEntity(pos, state);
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
    return state.get(KIND) == DepositBoxKind.TOP ? PRIZE_CHEST_SHAPE : SHAPE;
  }

  @Override
  protected ActionResult onUse(
      final BlockState state,
      final World world,
      final BlockPos pos,
      final PlayerEntity player,
      final BlockHitResult hit) {
    if (world instanceof ServerWorld server && player instanceof ServerPlayerEntity opener) {
      DepositBoxOpening.open(server, pos, state, opener);
    }
    return ActionResult.success(world.isClient());
  }

  @Override
  protected void scheduledTick(
      final BlockState state, final ServerWorld world, final BlockPos pos, final Random random) {
    if (world.getBlockEntity(pos) instanceof DepositBoxBlockEntity box) {
      box.tickViewers();
    }
  }
}
