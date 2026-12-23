package com.grahambartley.heistcraft.vault.clock;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.vault.VaultOccupants;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.vault.world.Doorstep;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.function.UnaryOperator;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;

public final class HeldPlaces {

  private static final long TICKS_PER_MINUTE = 1200L;

  private HeldPlaces() {}

  public static void second(final ServerWorld world, final VaultSite site) {
    expire(world, site, HeistClocks.online(world.getServer()));
  }

  private static void expire(
      final ServerWorld world, final VaultSite site, final Set<UUID> online) {
    if (!site.run().heldUntil().isEmpty()) {
      VaultSites.of(world)
          .updateRun(site.key(), run -> run.withHoldsExpired(online, world.getTime()));
    }
  }

  public static void leave(final ServerPlayerEntity player) {
    final UUID id = player.getUuid();
    onEveryClock(player, run -> run.withClockPaused(id, player.getWorld().getTime()));
    if (!player.isAlive() || VaultWards.isExempt(player)) {
      return;
    }
    final ServerWorld world = player.getServerWorld();
    final long until =
        world.getTime()
            + ServerConfigHolder.current().vaults().disconnectHoldMinutes() * TICKS_PER_MINUTE;
    final VaultSites sites = VaultSites.of(world);
    sites
        .activeAt(player.getBlockPos())
        .ifPresent(
            site -> {
              sites.updateRun(site.key(), run -> run.withHeldUntil(id, until));
              VaultOccupants.forget(world, site, id);
            });
  }

  public static void comeBack(final ServerPlayerEntity player) {
    final UUID id = player.getUuid();
    onEveryClock(player, run -> run.withClockResumed(id, player.getWorld().getTime()));
    final Set<UUID> others = new HashSet<>(HeistClocks.online(player.getServer()));
    others.remove(id);
    final ServerWorld world = player.getServerWorld();
    final VaultSites sites = VaultSites.of(world);
    for (final VaultSite site : sites.active()) {
      expire(world, site, others);
      final VaultSite settled = sites.latest(site);
      if (settled.run().shownOut().contains(id)) {
        sites.updateRun(site.key(), run -> run.withoutShownOut(id));
        if (site.contains(player.getBlockPos())) {
          showOut(world, settled, player);
        }
      }
    }
  }

  private static void showOut(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    final Vec3d feet = Doorstep.of(world, site).toBottomCenterPos();
    player.stopRiding();
    player.teleport(world, feet.x, feet.y, feet.z, player.getYaw(), player.getPitch());
  }

  private static void onEveryClock(
      final ServerPlayerEntity player, final UnaryOperator<VaultRun> change) {
    for (final ServerWorld world : player.getServer().getWorlds()) {
      final VaultSites sites = VaultSites.of(world);
      for (final VaultSite site : sites.active()) {
        if (site.run().clocks().containsKey(player.getUuid())) {
          sites.updateRun(site.key(), change);
        }
      }
    }
  }
}
