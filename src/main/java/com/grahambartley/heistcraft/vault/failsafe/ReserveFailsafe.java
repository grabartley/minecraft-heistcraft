package com.grahambartley.heistcraft.vault.failsafe;

import com.grahambartley.heistcraft.vault.site.VaultSite;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;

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
  public void onQuiet(final ServerWorld world, final VaultSite site) {
    WardenCall.dismiss(world, site);
  }

  @Override
  public void restoreIn(final ServerWorld world, final VaultSite site, final ChunkPos chunk) {
    moat.drainIn(world, site, chunk);
  }
}
