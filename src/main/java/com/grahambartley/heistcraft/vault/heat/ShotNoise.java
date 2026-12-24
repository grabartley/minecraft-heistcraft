package com.grahambartley.heistcraft.vault.heat;

import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.gunsmith.RoundKind;
import com.grahambartley.heistcraft.vault.enemy.GuardLures;
import com.grahambartley.heistcraft.vault.result.HeistRecorder;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.shared.guns.api.GunEvents;
import com.grahambartley.shared.guns.api.GunInfo;
import com.grahambartley.shared.guns.api.GunStat;
import com.grahambartley.shared.guns.api.Hands;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class ShotNoise {

  private static final long PISTOL_REST_TICKS = 20L;
  private static final Map<UUID, Long> LAST_PISTOL_SHOT = new HashMap<>();

  private ShotNoise() {}

  public static void register() {
    GunEvents.FIRED.register(ShotNoise::fired);
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> LAST_PISTOL_SHOT.clear());
  }

  private static void fired(final GunEvents.Shot shot) {
    final LivingEntity shooter = shot.shooter();
    if (!(shooter.getWorld() instanceof ServerWorld world) || VaultWards.isExempt(shooter)) {
      return;
    }
    final BlockPos from = shooter.getBlockPos();
    if (VaultSites.of(world).activeAt(from).isEmpty()) {
      return;
    }
    if (shooter instanceof ServerPlayerEntity player && !shot.stats().flag(GunStat.SUPPRESSED)) {
      HeistRecorder.firedLoud(player);
    }
    GuardLures.lure(world, from, shot.heardAt());
    if (Gunsmithing.roundOf(shot.round().getItem())
        .filter(Round.BREACHING_SHELL::equals)
        .isPresent()) {
      VaultHeat.raiseToBandAt(world, from, HeatBand.ALARM, HeatSource.EXPLOSIVE);
    } else if (!shot.stats().flag(GunStat.SUPPRESSED)) {
      loud(world, shooter, from, sourceOf(world, shot));
    }
  }

  private static void loud(
      final ServerWorld world,
      final LivingEntity shooter,
      final BlockPos from,
      final HeatSource source) {
    if (source == HeatSource.PISTOL_SHOT) {
      final long now = world.getTime();
      if (!rested(LAST_PISTOL_SHOT.get(shooter.getUuid()), now)) {
        return;
      }
      LAST_PISTOL_SHOT.values().removeIf(last -> rested(last, now));
      LAST_PISTOL_SHOT.put(shooter.getUuid(), now);
    }
    VaultHeat.add(world, from, source);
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
