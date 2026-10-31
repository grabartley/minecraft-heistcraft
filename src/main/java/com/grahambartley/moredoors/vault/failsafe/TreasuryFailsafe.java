package com.grahambartley.moredoors.vault.failsafe;

import com.grahambartley.moredoors.vault.site.VaultSite;
import net.minecraft.server.world.ServerWorld;

public final class TreasuryFailsafe implements VaultFailsafe {

  @Override
  public void run(final ServerWorld world, final VaultSite site, final long elapsedTicks) {
    FloorDrop.run(world, site);
  }

  @Override
  public void restore(final ServerWorld world, final VaultSite site) {
    FloorDrop.restore(world, site);
  }
}
