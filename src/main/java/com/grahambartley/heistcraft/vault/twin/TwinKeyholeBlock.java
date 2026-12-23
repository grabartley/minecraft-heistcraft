package com.grahambartley.heistcraft.vault.twin;

import com.grahambartley.heistcraft.keyhole.KeyholeShapes;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.world.VaultFixtureBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.enums.BlockFace;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public final class TwinKeyholeBlock extends HorizontalFacingBlock
    implements BlockEntityProvider, VaultFixtureBlock {

  public static final MapCodec<TwinKeyholeBlock> CODEC = createCodec(TwinKeyholeBlock::new);
  public static final BooleanProperty TURNED = BooleanProperty.of("turned");

  public TwinKeyholeBlock(final Settings settings) {
    super(settings);
    setDefaultState(getDefaultState().with(FACING, Direction.NORTH).with(TURNED, false));
  }

  @Override
  protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
    return CODEC;
  }

  @Override
  protected void appendProperties(final StateManager.Builder<Block, BlockState> builder) {
    builder.add(FACING, TURNED);
  }

  @Override
  protected VoxelShape getOutlineShape(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final ShapeContext context) {
    return KeyholeShapes.of(BlockFace.WALL, state.get(FACING));
  }

  @Override
  public VaultFixture fixture() {
    return VaultFixture.TWIN_KEYHOLE;
  }

  @Override
  public void found(
      final ServerWorld world, final VaultSite site, final BlockPos pos, final BlockState state) {
    world.setBlockState(pos, state.with(TURNED, false), Block.NOTIFY_LISTENERS);
  }

  @Override
  public BlockEntity createBlockEntity(final BlockPos pos, final BlockState state) {
    return new TwinKeyholeBlockEntity(pos, state);
  }

  @Override
  protected ActionResult onUse(
      final BlockState state,
      final World world,
      final BlockPos pos,
      final PlayerEntity player,
      final BlockHitResult hit) {
    if (world instanceof ServerWorld server && player instanceof ServerPlayerEntity turner) {
      TwinKeyholeUse.use(server, pos, turner);
    }
    return ActionResult.success(world.isClient());
  }

  @Override
  protected void scheduledTick(
      final BlockState state, final ServerWorld world, final BlockPos pos, final Random random) {
    TwinKeyholeUse.springBack(world, pos, state);
  }
}
