package com.grahambartley.heistcraft.vault.failsafe;

import com.grahambartley.heistcraft.vault.enemy.VaultDrowned;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;

public final class TidewatchFailsafe implements VaultFailsafe {

  private final FluidRise tide = FluidRise.water();

  @Override
  public void run(final ServerWorld world, final VaultSite site, final long elapsedTicks) {
    final boolean firstSurge =
        site.run().failsafeStage() == 0 && site.run().failsafeProgress() == 0L;
    tide.rise(world, site, site.wards(), elapsedTicks);
    if (firstSurge) {
      VaultDrowned.riseWithTheTide(world, site);
    }
  }

  @Override
  public void onQuiet(final ServerWorld world, final VaultSite site) {
    VaultDrowned.dismissCalledOut(world, site);
  }

  @Override
  public void restoreIn(final ServerWorld world, final VaultSite site, final ChunkPos chunk) {
    tide.drainIn(world, site, chunk);
  }
}
