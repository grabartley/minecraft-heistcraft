package com.grahambartley.heistcraft.awareness;

import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.shared.awareness.api.WatcherSight;
import com.grahambartley.shared.guns.api.GunEvents;
import java.util.Optional;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class Provocations {

  private Provocations() {}

  static void register() {
    ServerLivingEntityEvents.AFTER_DAMAGE.register(
        (entity, source, base, taken, blocked) -> hurt(entity, source));
    ServerLivingEntityEvents.AFTER_DEATH.register(Provocations::died);
    GunEvents.FIRED.register(shot -> armed(shot.shooter(), Crime.FIRED_GUN));
    GunEvents.HIT.register(
        (hit, damage) -> {
          shotAtLocals(hit.shooter(), hit.target());
          return damage;
        });
  }

  public static void threw(final Entity thrower) {
    armed(thrower, Crime.EXPLOSIVE);
  }

  private static void hurt(final LivingEntity victim, final DamageSource source) {
    if (HeistWatchers.isWatcher(victim) && culprit(source.getAttacker()).isPresent()) {
      final ServerPlayerEntity player = culprit(source.getAttacker()).get();
      commit(player, victim.getBlockPos(), Crime.FIGHTING);
      if (!Stuns.isAsleep(victim) && HeistWatchers.notices(victim, player)) {
        HeistWatchers.alert(victim, player);
      }
    }
  }

  private static void died(final LivingEntity victim, final DamageSource source) {
    if (!HeistWatchers.canWatch(victim)) {
      return;
    }
    culprit(source.getAttacker())
        .ifPresent(player -> commit(player, victim.getBlockPos(), Crime.FIGHTING));
    HeistWatchers.forget(victim);
  }

  private static void armed(final Entity actor, final Crime crime) {
    culprit(actor)
        .ifPresent(
            player -> {
              commit(player, player.getBlockPos(), crime);
              siteAt(player, player.getBlockPos())
                  .filter(site -> site.warded(player.getBlockPos()))
                  .ifPresent(
                      site -> HeistWatchers.alertThoseWhoSee(player.getServerWorld(), player));
            });
  }

  private static void shotAtLocals(final Entity shooter, final Entity target) {
    if (target instanceof VillagerEntity || target instanceof IronGolemEntity) {
      culprit(shooter)
          .ifPresent(player -> HeistWatchers.alertThoseWhoSee(player.getServerWorld(), player));
    }
  }

  private static void commit(
      final ServerPlayerEntity player, final BlockPos at, final Crime crime) {
    siteAt(player, at)
        .ifPresent(
            site ->
                CrimeLog.shared()
                    .commit(player.getUuid(), crime, site.key(), player.getServer().getTicks()));
  }

  private static Optional<VaultSite> siteAt(final ServerPlayerEntity player, final BlockPos at) {
    return VaultSites.of(player.getServerWorld()).at(at).filter(site -> !site.run().retired());
  }

  private static Optional<ServerPlayerEntity> culprit(final Entity entity) {
    return entity instanceof ServerPlayerEntity player
            && player.getWorld() instanceof ServerWorld
            && WatcherSight.seeable(player)
        ? Optional.of(player)
        : Optional.empty();
  }
}
