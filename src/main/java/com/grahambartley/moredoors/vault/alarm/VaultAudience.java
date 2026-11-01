package com.grahambartley.moredoors.vault.alarm;

import com.grahambartley.moredoors.vault.site.VaultSite;
import java.util.List;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class VaultAudience {

  private VaultAudience() {}

  public static List<ServerPlayerEntity> of(final ServerWorld world, final VaultSite site) {
    return world.getPlayers(player -> site.contains(player.getBlockPos()));
  }
}
