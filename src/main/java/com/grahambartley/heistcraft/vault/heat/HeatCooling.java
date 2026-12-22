package com.grahambartley.heistcraft.vault.heat;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.vault.enemy.VaultGarrison;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import net.minecraft.server.world.ServerWorld;

public final class HeatCooling {

  private HeatCooling() {}

  public static void second(
      final ServerWorld world,
      final VaultSite site,
      final boolean present,
      final boolean anyoneInside) {
    final VaultRun run = site.run();
    if (run.heat() <= 0) {
      return;
    }
    final VaultConfig config = ServerConfigHolder.current().vaults();
    if (HeatRules.resets(
        world.getTime(), run.lastInsideTick(), config.heatResetMinutes(), anyoneInside)) {
      VaultHeat.setHeat(world, site, 0);
    } else if (present
        && HeatRules.cools(run.band(), VaultGarrison.bellringerRunning(world, site))) {
      cool(world, site, config.heatCooling());
    }
  }

  private static void cool(final ServerWorld world, final VaultSite site, final int cooling) {
    final int tenths = site.run().coolingTenths() + HeatRules.coolingTenths(cooling);
    final int fall = HeatRules.wholeHeat(tenths);
    VaultSites.of(world)
        .updateRun(site.key(), run -> run.withCooling(HeatRules.tenthsLeft(tenths)));
    if (fall > 0) {
      VaultHeat.setHeat(world, site, Math.max(site.run().heat() - fall, 0));
    }
  }
}
