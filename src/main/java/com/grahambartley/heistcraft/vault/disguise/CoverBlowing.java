package com.grahambartley.heistcraft.vault.disguise;

import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import com.grahambartley.heistcraft.vault.heat.VaultHeat;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

public final class CoverBlowing {

  public static final String BLOWN_KEY = "heistcraft.cover.blown";

  private CoverBlowing() {}

  public static void crimeSeen(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    if (Disguises.covered(world, site, player)) {
      blow(world, site, player);
    }
  }

  public static void blow(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    CoverLedger.of(world).update(site.key(), player.getUuid(), PlayerCover::asBurned);
    final VaultSites sites = VaultSites.of(world);
    VaultHeat.raiseToBand(
        world, sites.byKey(site.key()).orElse(site), HeatBand.ALARM, HeatSource.COVER_BLOWN);
    player.sendMessage(Text.translatable(BLOWN_KEY), true);
    CoverSync.refresh(world, sites.byKey(site.key()).orElse(site), player);
  }
}
