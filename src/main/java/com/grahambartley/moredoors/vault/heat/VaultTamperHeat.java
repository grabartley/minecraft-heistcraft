package com.grahambartley.moredoors.vault.heat;

import com.grahambartley.moredoors.lock.DoorLocks;
import com.grahambartley.moredoors.lock.LockTamper;
import com.grahambartley.moredoors.lock.LockTamperEvents;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class VaultTamperHeat {

  private VaultTamperHeat() {}

  public static void register() {
    LockTamperEvents.TAMPERED.register(VaultTamperHeat::onTampered);
  }

  private static void onTampered(
      final ServerWorld world, final BlockPos anchor, final LockTamper tamper) {
    switch (tamper) {
      case SNAPPED -> VaultHeat.add(world, anchor, HeatSource.SNAPPED_PICK);
      case GAVE_UP -> VaultHeat.add(world, anchor, HeatSource.GAVE_UP);
      case SLIPPED ->
          DoorLocks.at(world, anchor)
              .ifPresent(
                  lock ->
                      VaultHeat.addAmount(
                          world, anchor, HeatSource.SLIP, HeatSource.slipHeat(lock.metal())));
    }
  }
}
