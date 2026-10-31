package com.grahambartley.moredoors.vault.alarm;

import com.grahambartley.moredoors.vault.heat.HeatBand;
import com.grahambartley.moredoors.vault.site.VaultFixture;
import com.grahambartley.moredoors.vault.world.VaultFixtureBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;

public final class VaultLampBlock extends Block implements VaultFixtureBlock {

  public static final EnumProperty<HeatBand> BAND = EnumProperty.of("band", HeatBand.class);

  public VaultLampBlock(final Settings settings) {
    super(settings);
    setDefaultState(getDefaultState().with(BAND, HeatBand.QUIET));
  }

  public static int lightOf(final BlockState state) {
    return switch (state.get(BAND)) {
      case QUIET -> 3;
      case STIRRING -> 9;
      case ALARM -> 13;
      case FAILSAFE -> 15;
    };
  }

  @Override
  protected void appendProperties(final StateManager.Builder<Block, BlockState> builder) {
    builder.add(BAND);
  }

  @Override
  public VaultFixture fixture() {
    return VaultFixture.LAMP;
  }
}
