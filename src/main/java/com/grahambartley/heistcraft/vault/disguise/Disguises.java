package com.grahambartley.heistcraft.vault.disguise;

import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class Disguises {

  private Disguises() {}

  public static boolean wearsDisguise(final PlayerEntity player) {
    return player.getEquippedStack(EquipmentSlot.CHEST).isIn(DisguiseTags.DISGUISES);
  }

  public static boolean covered(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    return !VaultWards.isExempt(player)
        && wearsDisguise(player)
        && !site.run().retired()
        && !CoverLedger.of(world).cover(site.key(), player.getUuid()).burned();
  }

  public static boolean covered(final ServerWorld world, final ServerPlayerEntity player) {
    return VaultSites.of(world)
        .at(player.getBlockPos())
        .filter(site -> covered(world, site, player))
        .isPresent();
  }

  public static CoverState stateOf(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    if (VaultWards.isExempt(player) || !wearsDisguise(player) || site.run().retired()) {
      return CoverState.NONE;
    }
    return CoverLedger.of(world).cover(site.key(), player.getUuid()).burned()
        ? CoverState.BLOWN
        : CoverState.HELD;
  }
}
