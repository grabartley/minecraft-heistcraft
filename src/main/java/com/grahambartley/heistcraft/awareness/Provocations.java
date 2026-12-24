package com.grahambartley.heistcraft.awareness;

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
  }

  public static void threw(final Entity thrower) {
    armed(thrower, Crime.EXPLOSIVE);
  }

  public static void struck(final ServerPlayerEntity attacker, final LivingEntity victim) {
    if (victim instanceof CountingOrderEntity member && HeistWatchers.isWatcher(member)) {
      culprit(attacker).ifPresent(player -> commitAgainst(player, member, Crime.FIGHTING));
    }
  }

  private static void hurt(
      final LivingEntity victim, final DamageSource source, final float dealt) {
    if (victim instanceof CountingOrderEntity member && HeistWatchers.isWatcher(member)) {
      attacker(source).ifPresent(player -> hurtBy(player, member, dealt));
    }
  }

  private static void hurtBy(
      final ServerPlayerEntity player, final CountingOrderEntity member, final float dealt) {
    if (dealt > 0.0f) {
      Assaults.remember(member, player.getUuid());
    }
    commitAgainst(player, member, Crime.FIGHTING);
    if (!Stuns.isOut(member) && HeistWatchers.notices(member, player)) {
      HeistWatchers.alert(member, player);
    }
  }

  private static void died(final LivingEntity victim, final DamageSource source) {
    if (victim instanceof CountingOrderEntity member) {
      killer(member, source).ifPresent(player -> commitAgainst(player, member, Crime.KILLING));
      HeistWatchers.forget(member);
    }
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

  private static void commitAgainst(
      final ServerPlayerEntity player, final CountingOrderEntity member, final Crime crime) {
    member.body().hurtBy(player);
    siteAt(player, member.getBlockPos())
        .ifPresent(
            site -> {
              HeistClocks.start(player.getServerWorld(), member.getBlockPos(), player);
              HeistWatchers.committed(player, site, crime);
            });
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
