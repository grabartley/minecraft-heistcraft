package com.grahambartley.moredoors.vault.alarm;

import com.grahambartley.moredoors.vault.heat.HeatBand;
import com.grahambartley.moredoors.vault.site.VaultFixture;
import com.grahambartley.moredoors.vault.site.VaultSite;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class VaultLamps {

  private VaultLamps() {}

  public static void show(final ServerWorld world, final VaultSite site, final HeatBand band) {
    for (final BlockPos pos : site.fixtures(VaultFixture.LAMP)) {
      final BlockState state = world.getBlockState(pos);
      if (state.getBlock() instanceof VaultLampBlock && state.get(VaultLampBlock.BAND) != band) {
        world.setBlockState(pos, state.with(VaultLampBlock.BAND, band));
      }
    }
  }
}
