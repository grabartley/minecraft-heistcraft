package com.grahambartley.heistcraft.awareness;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.stun.Stuns;
import com.grahambartley.heistcraft.vault.clock.HeistClocks;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.shared.awareness.api.WatcherSight;
import com.grahambartley.shared.guns.api.GunEvents;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class Provocations {

  private Provocations() {}

  static void register() {
    ServerLivingEntityEvents.AFTER_DAMAGE.register(
        (entity, source, base, taken, blocked) -> hurt(entity, source, base));
    ServerLivingEntityEvents.AFTER_DEATH.register(Provocations::died);
    GunEvents.FIRED.register(shot -> armed(shot.shooter(), Crime.FIRED_GUN));
    GunEvents.HIT.register(
        (hit, damage) -> {
          attackedLocal(hit.shooter(), hit.target());
          return damage;
        });
  }

  public static void threw(final Entity thrower) {
    armed(thrower, Crime.EXPLOSIVE);
  }

  public static void struck(final ServerPlayerEntity attacker, final LivingEntity victim) {
    if (HeistWatchers.isWatcher(victim)) {
      culprit(attacker).ifPresent(player -> commitAgainst(player, victim, Crime.FIGHTING, true));
    }
  }

  private static void hurt(
      final LivingEntity victim, final DamageSource source, final float dealt) {
    final Optional<ServerPlayerEntity> attacker = attacker(source);
    if (HeistWatchers.isWatcher(victim) && attacker.isPresent()) {
      final ServerPlayerEntity player = attacker.get();
      if (dealt > 0.0f) {
        Assaults.remember(victim, player.getUuid());
      }
      commitAgainst(player, victim, Crime.FIGHTING, Weapons.used(source, dealt));
      if (source.isIn(DamageTypeTags.IS_EXPLOSION)) {
        attackedLocal(player, victim);
      }
      if (!Stuns.isOut(victim) && HeistWatchers.notices(victim, player)) {
        HeistWatchers.alert(victim, player);
      }
    }
  }

  private static void died(final LivingEntity victim, final DamageSource source) {
    if (!HeistWatchers.canWatch(victim)) {
      return;
    }
    killer(victim, source)
        .ifPresent(
            player -> {
              commitAgainst(player, victim, Crime.KILLING, true);
              if (source.isIn(DamageTypeTags.IS_EXPLOSION)) {
                attackedLocal(player, victim);
              }
            });
    HeistWatchers.forget(victim);
  }

  private static Optional<ServerPlayerEntity> killer(
      final LivingEntity victim, final DamageSource source) {
    final Optional<UUID> blamed = Assaults.takeBlame(victim);
    return source.getAttacker() == null || isOwnDoing(source)
        ? blamed
            .map(id -> victim.getServer().getPlayerManager().getPlayer(id))
            .flatMap(Provocations::culprit)
        : culprit(source.getAttacker());
  }

  private static Optional<ServerPlayerEntity> attacker(final DamageSource source) {
    return isOwnDoing(source) ? Optional.empty() : culprit(source.getAttacker());
  }

  private static boolean isOwnDoing(final DamageSource source) {
    return source.isOf(DamageTypes.THORNS);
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

  private static void attackedLocal(final Entity attacker, final Entity target) {
    if (isLocal(target)) {
      culprit(attacker)
          .ifPresent(player -> HeistWatchers.alertThoseWhoSee(player.getServerWorld(), player));
    }
  }

  private static void commitAgainst(
      final ServerPlayerEntity player,
      final LivingEntity victim,
      final Crime crime,
      final boolean armed) {
    final Optional<VaultSite> site = siteAt(player, victim.getBlockPos());
    if (site.isPresent()) {
      if (victim instanceof CountingOrderEntity) {
        HeistClocks.start(player.getServerWorld(), victim.getBlockPos(), player);
      }
      HeistWatchers.committed(player, site.get(), crime);
    } else if (armed && isLocal(victim) && ServerConfigHolder.current().wanted().wantedEnabled()) {
      HeistWatchers.committed(player, crime, Optional.empty());
    }
  }

  private static boolean isLocal(final Entity entity) {
    return entity instanceof VillagerEntity || entity instanceof IronGolemEntity;
  }

  private static void commit(
      final ServerPlayerEntity player, final BlockPos at, final Crime crime) {
    siteAt(player, at).ifPresent(site -> HeistWatchers.committed(player, site, crime));
  }

  private static Optional<VaultSite> siteAt(final ServerPlayerEntity player, final BlockPos at) {
    return VaultSites.of(player.getServerWorld()).activeAt(at);
  }

  private static Optional<ServerPlayerEntity> culprit(final Entity entity) {
    return entity instanceof ServerPlayerEntity player
            && player.getWorld() instanceof ServerWorld
            && WatcherSight.seeable(player)
        ? Optional.of(player)
        : Optional.empty();
  }
}
