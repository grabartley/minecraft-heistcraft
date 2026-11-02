package com.grahambartley.moredoors.vault.heat;

import com.grahambartley.moredoors.lock.LockTamper;
import com.grahambartley.moredoors.lock.LockTamperEvents;
import com.grahambartley.moredoors.vault.enemy.VaultWitnesses;
import com.grahambartley.moredoors.vault.seal.VaultWards;
import com.grahambartley.moredoors.vault.site.VaultSites;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class VaultTamperHeat {

  private VaultTamperHeat() {}

  public static void register() {
    LockTamperEvents.TAMPERED.register(VaultTamperHeat::onTampered);
  }

  private static void onTampered(
      final ServerWorld world,
      final BlockPos anchor,
      final LockTamper tamper,
      final ServerPlayerEntity player) {
    if (VaultWards.isExempt(player)) {
      return;
    }
    VaultSites.of(world)
        .at(anchor)
        .filter(site -> !site.run().retired())
        .filter(site -> VaultWitnesses.caught(world, site, player))
        .ifPresent(
            site ->
                VaultHeat.add(
                    world,
                    anchor,
                    tamper == LockTamper.SNAPPED ? HeatSource.SNAPPED_PICK : HeatSource.GAVE_UP));
  }
}
