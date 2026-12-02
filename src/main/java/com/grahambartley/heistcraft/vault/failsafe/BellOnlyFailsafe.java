package com.grahambartley.heistcraft.vault.failsafe;

import com.grahambartley.heistcraft.vault.site.VaultSite;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;

public final class BellOnlyFailsafe implements VaultFailsafe {

  public static final BellOnlyFailsafe INSTANCE = new BellOnlyFailsafe();

  private BellOnlyFailsafe() {}

  @Override
  public void run(final ServerWorld world, final VaultSite site, final long elapsedTicks) {}

  @Override
  public void restoreIn(final ServerWorld world, final VaultSite site, final ChunkPos chunk) {}
}
