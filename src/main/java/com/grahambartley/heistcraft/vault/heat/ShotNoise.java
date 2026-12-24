package com.grahambartley.heistcraft.vault.heat;

import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.gunsmith.RoundKind;
import com.grahambartley.heistcraft.hearing.HeardNoise;
import com.grahambartley.heistcraft.vault.enemy.VaultNoise;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.shared.guns.api.GunEvents;
import com.grahambartley.shared.guns.api.GunInfo;
import com.grahambartley.shared.guns.api.Hands;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;

public final class ShotNoise {

  private static final long PISTOL_REST_TICKS = 20L;
  private static final Map<UUID, Long> LAST_PISTOL_SHOT = new HashMap<>();

  private ShotNoise() {}

  public static void register() {
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> LAST_PISTOL_SHOT.clear());
  }

  public static void heard(
      final ServerWorld world,
      final GunEvents.Shot shot,
      final HeardNoise noise,
      final Collection<Long> heardIn) {
    for (final long key : heardIn) {
      VaultSites.of(world)
          .activeByKey(key)
          .ifPresent(site -> heardInside(world, site, shot, noise));
    }
  }

  private static void heardInside(
      final ServerWorld world,
      final VaultSite site,
      final GunEvents.Shot shot,
      final HeardNoise noise) {
    final boolean firedHere = site.contains(noise.pos());
    final boolean breaching =
        Gunsmithing.roundOf(shot.round().getItem())
            .filter(Round.BREACHING_SHELL::equals)
            .isPresent();
    final HeatBand atLeast = raisesTo(firedHere, breaching);
    final HeatSource source =
        atLeast == HeatBand.ALARM ? HeatSource.EXPLOSIVE : sourceOf(world, shot);
    VaultNoise.hear(world, site, noise);
    VaultHeat.raiseToBand(world, site, atLeast, source);
    if (!firedHere) {
      return;
    }
    if (!breaching && countsNow(shot.shooter().getUuid(), source, noise.tick())) {
      VaultHeat.add(world, site, source);
    }
    VaultSculkCreep.grow(world, noise.pos());
  }

  static HeatBand raisesTo(final boolean firedHere, final boolean breaching) {
    return firedHere && breaching ? HeatBand.ALARM : HeatBand.STIRRING;
  }

  private static boolean countsNow(final UUID shooter, final HeatSource source, final long now) {
    if (source != HeatSource.PISTOL_SHOT) {
      return true;
    }
    if (!rested(LAST_PISTOL_SHOT.get(shooter), now)) {
      return false;
    }
    LAST_PISTOL_SHOT.values().removeIf(last -> rested(last, now));
    LAST_PISTOL_SHOT.put(shooter, now);
    return true;
  }

  static boolean rested(final Long lastShot, final long now) {
    return lastShot == null || now < lastShot || now - lastShot >= PISTOL_REST_TICKS;
  }

  static HeatSource sourceOf(final Optional<Firearm> ours, final Optional<Hands> hands) {
    final boolean light =
        ours.map(gun -> gun.rounds() == RoundKind.PISTOL)
            .orElseGet(() -> hands.filter(Hands.ONE::equals).isPresent());
    return light ? HeatSource.PISTOL_SHOT : HeatSource.HEAVY_SHOT;
  }

  private static HeatSource sourceOf(final ServerWorld world, final GunEvents.Shot shot) {
    final ItemStack gun = firedFrom(shot);
    return sourceOf(
        Gunsmithing.firearmOf(gun.getItem()), GunInfo.of(world, gun).map(GunInfo::hands));
  }

  private static ItemStack firedFrom(final GunEvents.Shot shot) {
    return shot.gun().isEmpty() && shot.projectile() instanceof PersistentProjectileEntity bullet
        ? bullet.getWeaponStack()
        : shot.gun();
  }
}
