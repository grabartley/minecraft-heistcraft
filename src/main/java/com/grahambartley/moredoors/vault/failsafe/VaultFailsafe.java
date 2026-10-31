package com.grahambartley.moredoors.vault.failsafe;

import com.grahambartley.moredoors.vault.site.VaultSite;
import net.minecraft.server.world.ServerWorld;

public interface VaultFailsafe {

  default void onAlarm(final ServerWorld world, final VaultSite site) {}

  void run(ServerWorld world, VaultSite site, long elapsedTicks);

  void restore(ServerWorld world, VaultSite site);
}
