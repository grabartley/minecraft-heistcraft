package com.grahambartley.moredoors.vault.failsafe;

import com.grahambartley.moredoors.vault.site.VaultSite;
import net.minecraft.server.world.ServerWorld;

public final class TidewatchFailsafe implements VaultFailsafe {

  private final FluidRise tide = FluidRise.water();

  @Override
  public void run(final ServerWorld world, final VaultSite site, final long elapsedTicks) {
    tide.rise(world, site, site.wards(), elapsedTicks);
  }

  @Override
  public void restore(final ServerWorld world, final VaultSite site) {
    tide.drain(world, site);
  }
}
