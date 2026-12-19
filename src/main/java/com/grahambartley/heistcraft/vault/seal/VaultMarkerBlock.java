package com.grahambartley.heistcraft.vault.seal;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.state.property.IntProperty;

public final class VaultMarkerBlock extends Block {

  public static final EnumProperty<VaultFixture> KIND = EnumProperty.of("kind", VaultFixture.class);
  public static final int MOST_PATROLS = 4;
  public static final IntProperty PATROL = IntProperty.of("patrol", 0, MOST_PATROLS - 1);
  public static final IntProperty ROUTE = IntProperty.of("route", 0, MOST_PATROLS - 1);

  public VaultMarkerBlock(final Settings settings) {
    super(settings);
    setDefaultState(
        getDefaultState().with(KIND, VaultFixture.ROUTE).with(PATROL, 0).with(ROUTE, 0));
  }

  @Override
  protected void appendProperties(final StateManager.Builder<Block, BlockState> builder) {
    builder.add(KIND, PATROL, ROUTE);
  }

  @Override
  protected BlockRenderType getRenderType(final BlockState state) {
    return BlockRenderType.INVISIBLE;
  }
}
