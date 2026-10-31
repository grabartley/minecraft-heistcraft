package com.grahambartley.moredoors.vault.failsafe;

import com.grahambartley.moredoors.vault.site.VaultSite;
import net.minecraft.server.world.ServerWorld;

public final class ReserveFailsafe implements VaultFailsafe {

  private final FluidRise moat = FluidRise.lava();

  @Override
  public void onAlarm(final ServerWorld world, final VaultSite site) {
    WardenCall.call(world, site);
  }

  @Override
  public void run(final ServerWorld world, final VaultSite site, final long elapsedTicks) {
    moat.rise(world, site, site.wards(), elapsedTicks);
  }

  @Override
  public void restore(final ServerWorld world, final VaultSite site) {
    WardenCall.dismiss(world, site);
    moat.drain(world, site);
  }
}
