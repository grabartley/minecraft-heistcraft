package com.grahambartley.moredoors.vault.failsafe;

import com.grahambartley.moredoors.vault.site.VaultSite;
import net.minecraft.server.world.ServerWorld;

public final class MintFailsafe implements VaultFailsafe {

  private final FluidRise pour = FluidRise.lava();

  @Override
  public void run(final ServerWorld world, final VaultSite site, final long elapsedTicks) {
    pour.rise(world, site, site.wards(), elapsedTicks);
  }

  @Override
  public void restore(final ServerWorld world, final VaultSite site) {
    pour.drain(world, site);
  }
}
