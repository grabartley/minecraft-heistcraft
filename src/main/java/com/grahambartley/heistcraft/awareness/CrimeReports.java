package com.grahambartley.heistcraft.awareness;

import com.grahambartley.heistcraft.awareness.CrimeLog.Act;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultNoise;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.heat.VaultHeat;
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
      final Act act) {
    VaultSites.of(world)
        .byKey(act.site())
        .filter(site -> !site.run().retired())
        .ifPresent(
            site -> {
              act.crime()
                  .heat()
                  .ifPresent(
                      source -> {
                        if (act.crime().raisesToAlarm()) {
                          VaultHeat.raiseToBand(world, site, HeatBand.ALARM, source);
                        } else {
                          VaultHeat.add(world, site, source);
                        }
                        VaultNoise.hear(world, site, player.getBlockPos());
                        if (watcher instanceof CountingOrderEntity member) {
                          member.witnessedCrime();
                        }
                      });
            });
  }
}
