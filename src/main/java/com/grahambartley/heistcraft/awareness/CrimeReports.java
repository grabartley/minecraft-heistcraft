package com.grahambartley.heistcraft.awareness;

import com.grahambartley.heistcraft.awareness.CrimeLog.Act;
import com.grahambartley.heistcraft.awareness.CrimeLog.Witnessed;
import com.grahambartley.heistcraft.hearing.HeardNoise;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.heat.HeatCause;
import com.grahambartley.heistcraft.vault.heat.VaultHeat;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import net.minecraft.entity.LivingEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class CrimeReports {

  private CrimeReports() {}

  public static void seen(
      final ServerWorld world,
      final LivingEntity watcher,
      final ServerPlayerEntity player,
      final Witnessed witnessed) {
    final Act act = witnessed.act();
    if (witnessed.news()) {
      act.site()
          .flatMap(VaultSites.of(world)::activeByKey)
          .ifPresent(site -> heatUp(world, site, watcher, player, act.crime()));
    }
    CrimeSeen.EVENT.invoker().onCrimeSeen(world, watcher, player, act);
  }

  private static void heatUp(
      final ServerWorld world,
      final VaultSite site,
      final LivingEntity watcher,
      final ServerPlayerEntity player,
      final Crime crime) {
    if (crime.heat().isEmpty()) {
      return;
    }
    final HeatCause cause = crime.heat().get().by(player);
    if (crime.raisesToAlarm()) {
      VaultHeat.raiseToBand(world, site, HeatBand.ALARM, cause);
    } else {
      VaultHeat.add(world, site, cause);
    }
    VaultEvents.NOISE
        .invoker()
        .onNoise(world, site, HeardNoise.noise(player.getBlockPos(), world.getTime()));
    if (watcher instanceof CountingOrderEntity member) {
      member.witnessedCrime();
    }
  }
}
