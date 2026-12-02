package com.grahambartley.heistcraft.vault.failsafe;

import com.grahambartley.heistcraft.vault.site.VaultSite;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;

public interface VaultFailsafe {

  default void onAlarm(final ServerWorld world, final VaultSite site) {}

  void run(ServerWorld world, VaultSite site, long elapsedTicks);

  default void onQuiet(final ServerWorld world, final VaultSite site) {}

  void restoreIn(ServerWorld world, VaultSite site, ChunkPos chunk);
}
