package com.grahambartley.heistcraft.vault.disguise;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.alarm.VaultAudience;
import com.grahambartley.heistcraft.vault.disguise.SuspicionRules.Watch;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultCrimes;
import com.grahambartley.heistcraft.vault.enemy.VaultWitnesses;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class CoverWatch {

  private static final int TICKS_PER_SECOND = 20;

  private CoverWatch() {}

  public static void register() {
    ServerTickEvents.END_WORLD_TICK.register(CoverWatch::tick);
    VaultEvents.ARMED.register((world, site) -> CoverLedger.of(world).clear(site.key()));
    VaultEvents.RETIRED.register((world, site) -> CoverLedger.of(world).clear(site.key()));
    CoverSync.register();
  }

  private static void tick(final ServerWorld world) {
    if (world.getTime() % TICKS_PER_SECOND != 0) {
      return;
    }
    for (final VaultSite site : VaultSites.of(world).all()) {
      if (!site.run().retired()) {
        watch(world, site);
      }
    }
  }

  private static void watch(final ServerWorld world, final VaultSite site) {
    final CoverLedger ledger = CoverLedger.of(world);
    final Set<UUID> watched = new HashSet<>();
    final List<ServerPlayerEntity> audience = VaultAudience.of(world, site);
    for (final ServerPlayerEntity player : audience) {
      if (Disguises.covered(world, site, player)) {
        watched.add(player.getUuid());
        judge(world, site, player, ledger);
      }
    }
    ledger.coolAllBut(site.key(), watched);
    final VaultSite latest = VaultSites.of(world).byKey(site.key()).orElse(site);
    audience.forEach(player -> CoverSync.refresh(world, latest, player));
  }

  private static void judge(
      final ServerWorld world,
      final VaultSite site,
      final ServerPlayerEntity player,
      final CoverLedger ledger) {
    final Watch watch = watchOf(site, player, VaultWitnesses.of(world, site, player));
    final int gain = ServerConfigHolder.current().heists().suspicionGain();
    final PlayerCover cover =
        ledger.update(
            site.key(),
            player.getUuid(),
            current ->
                current.withSuspicion(
                    SuspicionRules.nextTenths(current.suspicionTenths(), watch, gain)));
    if (SuspicionRules.blown(cover.suspicionTenths()) && !VaultWards.isExempt(player)) {
      CoverBlowing.blow(world, site, player);
    }
  }

  static Watch watchOf(
      final VaultSite site,
      final ServerPlayerEntity player,
      final List<CountingOrderEntity> watchers) {
    if (watchers.isEmpty()) {
      return Watch.UNSEEN;
    }
    return new Watch(
        true,
        watchers.stream().anyMatch(guard -> guard.distanceTo(player) <= SuspicionRules.CLOSE_REACH),
        player.isSprinting(),
        drawsSuspicion(player.getMainHandStack()) || drawsSuspicion(player.getOffHandStack()),
        player.getInventory().containsAny(stack -> stack.isIn(DisguiseTags.LOOT_BAGS)),
        VaultCrimes.isStaffOnly(site, player.getBlockPos()));
  }

  private static boolean drawsSuspicion(final ItemStack stack) {
    return stack.isIn(DisguiseTags.DRAWS_SUSPICION);
  }
}
