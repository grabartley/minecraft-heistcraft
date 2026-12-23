package com.grahambartley.heistcraft.vault.alarm;

import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.List;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class VaultAudience {

  private VaultAudience() {}

  public static List<ServerPlayerEntity> of(final ServerWorld world, final VaultSite site) {
    return world.getPlayers(player -> site.contains(player.getBlockPos()));
  }

  public static List<ServerPlayerEntity> alive(final ServerWorld world, final VaultSite site) {
    return of(world, site).stream().filter(ServerPlayerEntity::isAlive).toList();
  }

  public static List<ServerPlayerEntity> robbing(final ServerWorld world, final VaultSite site) {
    return of(world, site).stream().filter(player -> !VaultWards.isExempt(player)).toList();
  }
}
