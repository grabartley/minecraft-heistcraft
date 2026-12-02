package com.grahambartley.heistcraft.vault.seal;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;

public final class VaultMarkerBlock extends Block {

  public static final EnumProperty<VaultFixture> KIND = EnumProperty.of("kind", VaultFixture.class);

  public VaultMarkerBlock(final Settings settings) {
    super(settings);
    setDefaultState(getDefaultState().with(KIND, VaultFixture.ROUTE));
  }

  @Override
  protected void appendProperties(final StateManager.Builder<Block, BlockState> builder) {
    builder.add(KIND);
  }

  @Override
  protected BlockRenderType getRenderType(final BlockState state) {
    return BlockRenderType.INVISIBLE;
  }
}
