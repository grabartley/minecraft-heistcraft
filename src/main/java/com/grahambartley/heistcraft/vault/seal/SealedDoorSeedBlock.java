package com.grahambartley.heistcraft.vault.seal;

import com.grahambartley.heistcraft.lock.LockMetal;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.IntProperty;

public final class SealedDoorSeedBlock extends HorizontalFacingBlock {

  public static final MapCodec<SealedDoorSeedBlock> CODEC = createCodec(SealedDoorSeedBlock::new);
  public static final EnumProperty<LockMetal> METAL = EnumProperty.of("metal", LockMetal.class);
  public static final IntProperty WIDTH = IntProperty.of("width", 1, 5);
  public static final IntProperty HEIGHT = IntProperty.of("height", 2, 6);

  public SealedDoorSeedBlock(final Settings settings) {
    super(settings);
    setDefaultState(getDefaultState().with(METAL, LockMetal.GOLD).with(WIDTH, 2).with(HEIGHT, 3));
  }

  @Override
  protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
    return CODEC;
  }

  @Override
  protected void appendProperties(final StateManager.Builder<Block, BlockState> builder) {
    builder.add(FACING, METAL, WIDTH, HEIGHT);
  }

  @Override
  protected BlockRenderType getRenderType(final BlockState state) {
    return BlockRenderType.INVISIBLE;
  }
}
