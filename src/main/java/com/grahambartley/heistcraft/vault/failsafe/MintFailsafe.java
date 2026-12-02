package com.grahambartley.heistcraft.vault.failsafe;

import com.grahambartley.heistcraft.vault.site.VaultSite;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;

public final class MintFailsafe implements VaultFailsafe {

  private final FluidRise pour = FluidRise.lava();

  @Override
  public void run(final ServerWorld world, final VaultSite site, final long elapsedTicks) {
    pour.rise(world, site, site.wards(), elapsedTicks);
  }

  @Override
  public void restoreIn(final ServerWorld world, final VaultSite site, final ChunkPos chunk) {
    pour.drainIn(world, site, chunk);
  }
}
