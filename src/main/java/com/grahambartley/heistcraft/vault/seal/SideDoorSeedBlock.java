package com.grahambartley.heistcraft.vault.seal;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.state.StateManager;

public final class SideDoorSeedBlock extends HorizontalFacingBlock {

  public static final MapCodec<SideDoorSeedBlock> CODEC = createCodec(SideDoorSeedBlock::new);

  public SideDoorSeedBlock(final Settings settings) {
    super(settings);
  }

  @Override
  protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
    return CODEC;
  }

  @Override
  protected void appendProperties(final StateManager.Builder<Block, BlockState> builder) {
    builder.add(FACING);
  }

  @Override
  protected BlockRenderType getRenderType(final BlockState state) {
    return BlockRenderType.INVISIBLE;
  }
}
