package com.grahambartley.heistcraft.vault.disguise;

import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.crew.Crews;
import com.grahambartley.heistcraft.passive.ConPassives;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import com.grahambartley.heistcraft.vault.heat.VaultHeat;
import com.grahambartley.heistcraft.vault.site.HeistDeeds;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.shared.awareness.api.AwarenessChannel;
import com.grahambartley.shared.awareness.api.AwarenessEvents;
import com.grahambartley.shared.awareness.api.Watcher;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

public final class CoverBlowing {

  public static final String BLOWN_KEY = "heistcraft.cover.blown";

  private CoverBlowing() {}

  public static void register() {
    AwarenessEvents.ALERTED.register(CoverBlowing::onAlerted);
    VaultEvents.ARMED.register((world, site) -> CoverLedger.of(world).clear(site.key()));
    VaultEvents.RETIRED.register((world, site) -> CoverLedger.of(world).clear(site.key()));
    CoverSync.register();
  }

  public static void blow(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    CoverLedger.of(world).burn(site.key(), player.getUuid());
    final VaultSites sites = VaultSites.of(world);
    final Set<UUID> crew =
        Set.copyOf(Crews.of(world.getServer()).roster().membersWith(player.getUuid()));
    final HeatBand band = bandFor(player, sites.latest(site).run().deedsOf(player.getUuid()));
    sites.updateRun(
        site.key(),
        run -> run.withCoverBlown(crew).withDeeds(player.getUuid(), HeistDeeds::withCoverBlown));
    VaultHeat.raiseToBand(world, sites.latest(site), band, HeatSource.COVER_BLOWN.by(player));
    player.sendMessage(Text.translatable(BLOWN_KEY), true);
    CoverSync.refresh(world, sites.latest(site), player);
  }

  public static HeatBand bandFor(final ServerPlayerEntity player, final HeistDeeds soFar) {
    return !soFar.coverBlown() && ConPassives.softensFirstBlownCover(player)
        ? HeatBand.STIRRING
        : HeatBand.ALARM;
  }

  private static void onAlerted(
      final AwarenessChannel channel, final Watcher watcher, final ServerPlayerEntity player) {
    if (channel != HeistWatchers.CHANNEL
        || !(watcher instanceof Watcher.EntityWatcher entityWatcher)) {
      return;
    }
    final ServerWorld world = player.getServerWorld();
    if (world.getEntity(entityWatcher.uuid()) instanceof CountingOrderEntity member) {
      member
          .site()
          .filter(site -> site.contains(player.getBlockPos()))
          .filter(site -> Disguises.covered(world, site, player))
          .ifPresent(site -> blow(world, site, player));
    }
  }
}
