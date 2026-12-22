package com.grahambartley.heistcraft.vault.heat;

import com.grahambartley.heistcraft.awareness.Crime;
import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.lock.LockTamper;
import com.grahambartley.heistcraft.lock.LockTamperEvents;
import com.grahambartley.heistcraft.lock.LockUseEvents;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.event.GameEvent;

public final class VaultTamperHeat {

  private VaultTamperHeat() {}

  public static void register() {
    LockTamperEvents.TAMPERED.register(VaultTamperHeat::onTampered);
    LockUseEvents.SCRAPED.register(VaultTamperHeat::onScraped);
  }

  private static void onScraped(
      final ServerWorld world, final BlockPos pos, final PlayerEntity picker) {
    if (VaultSites.of(world).at(pos).isPresent()) {
      world.emitGameEvent(picker, GameEvent.BLOCK_ACTIVATE, pos);
    }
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
        .ifPresent(
            site ->
                HeistWatchers.committed(
                    player,
                    site,
                    tamper == LockTamper.SNAPPED ? Crime.SNAPPED_PICK : Crime.GAVE_UP));
  }
}
