package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.vault.kit.glass.CuttableGlass;
import net.fabricmc.api.ModInitializer;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public final class TestGlassCase implements ModInitializer {

  private static final Identifier ID = Identifier.of("heistcraft_gametest", "test_glass_case");
  static final int TICKS = 160;
  static final BooleanProperty OPEN = Properties.OPEN;
  static final Block BLOCK = new CaseBlock(AbstractBlock.Settings.create().strength(-1.0f));

  @Override
  public void onInitialize() {
    Registry.register(Registries.BLOCK, ID, BLOCK);
  }

  private static final class CaseBlock extends Block implements CuttableGlass {

    private CaseBlock(final Settings settings) {
      super(settings);
      setDefaultState(getDefaultState().with(OPEN, false));
    }

    @Override
    protected void appendProperties(final StateManager.Builder<Block, BlockState> builder) {
      builder.add(OPEN);
    }

    @Override
    public int ticksToCutGlass(final BlockState state) {
      return state.get(OPEN) ? 0 : TICKS;
    }

    @Override
    public boolean cutGlassOpen(
        final ServerWorld world,
        final BlockPos pos,
        final BlockState state,
        final ServerPlayerEntity cutter) {
      return world.setBlockState(pos, state.with(OPEN, true));
    }
  }
}
