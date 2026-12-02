package com.grahambartley.heistcraft.vault.failsafe;

import com.grahambartley.heistcraft.vault.site.VaultSite;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;

public final class TreasuryFailsafe implements VaultFailsafe {

  @Override
  public void run(final ServerWorld world, final VaultSite site, final long elapsedTicks) {
    FloorDrop.run(world, site);
  }

  @Override
  public void restoreIn(final ServerWorld world, final VaultSite site, final ChunkPos chunk) {
    FloorDrop.restoreIn(world, site, chunk);
  }
}
