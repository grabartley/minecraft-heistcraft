package com.grahambartley.heistcraft.vault.alarm;

import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.world.VaultFixtureBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.math.BlockPos;

public final class VaultLampBlock extends Block implements VaultFixtureBlock, BlockEntityProvider {

  public static final EnumProperty<HeatBand> BAND = EnumProperty.of("band", HeatBand.class);
  public static final BooleanProperty DIMMED = BooleanProperty.of("dimmed");
  public static final BooleanProperty DARK = BooleanProperty.of("dark");

  private static final int DIMMED_BY = 4;

  public VaultLampBlock(final Settings settings) {
    super(settings);
    setDefaultState(
        getDefaultState().with(BAND, HeatBand.QUIET).with(DIMMED, false).with(DARK, false));
  }

  public static int lightOf(final BlockState state) {
    if (state.get(DARK)) {
      return 0;
    }
    final int bright =
        switch (state.get(BAND)) {
          case QUIET -> 3;
          case STIRRING -> 9;
          case ALARM -> 13;
          case FAILSAFE -> 15;
        };
    return state.get(DIMMED) ? bright - DIMMED_BY : bright;
  }

  public static boolean sirens(final BlockState state) {
    return state.get(BAND).atLeast(HeatBand.ALARM) && !state.get(DARK);
  }

  @Override
  public BlockEntity createBlockEntity(final BlockPos pos, final BlockState state) {
    return new VaultLampBlockEntity(pos, state);
  }

  @Override
  protected void appendProperties(final StateManager.Builder<Block, BlockState> builder) {
    builder.add(BAND, DIMMED, DARK);
  }

  @Override
  public VaultFixture fixture() {
    return VaultFixture.LAMP;
  }
}
