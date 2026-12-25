package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.hearing.HeardNoise;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.alarm.VaultAudience;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class VaultNoise {

  private static final long FORGOTTEN_AFTER_TICKS = 600L;
  private static final Map<DimensionKey, HeardNoise> LAST = new HashMap<>();

  private VaultNoise() {}

  public static void register() {
    VaultEvents.NOISE.register(VaultNoise::hear);
    VaultEvents.BAND_CHANGED.register(VaultNoise::onBandChanged);
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> LAST.clear());
  }

  public static void hear(final ServerWorld world, final VaultSite site, final BlockPos pos) {
    hear(world, site, HeardNoise.noise(pos, world.getTime()));
  }

  public static void hear(final ServerWorld world, final VaultSite site, final HeardNoise heard) {
    if (!heard.placed() && last(world, site).isPresent()) {
      return;
    }
    LAST.merge(DimensionKey.of(world, site), heard, HeardNoise::orShotAtOnce);
  }

  public static Optional<HeardNoise> last(final ServerWorld world, final VaultSite site) {
    return remembered(world, site).filter(HeardNoise::placed);
  }

  private static Optional<HeardNoise> remembered(final ServerWorld world, final VaultSite site) {
    return Optional.ofNullable(LAST.get(DimensionKey.of(world, site)))
        .filter(heard -> world.getTime() - heard.tick() <= FORGOTTEN_AFTER_TICKS);
  }

  public static Optional<BlockPos> nearestPlayer(
      final ServerWorld world, final VaultSite site, final BlockPos from) {
    return VaultAudience.of(world, site).stream()
        .filter(player -> !VaultWards.isExempt(player))
        .map(player -> player.getBlockPos())
        .min(Comparator.comparingDouble(pos -> pos.getSquaredDistance(from)));
  }

  private static void onBandChanged(
      final ServerWorld world, final VaultSite site, final HeatBand from, final HeatBand to) {
    if (to == HeatBand.STIRRING && remembered(world, site).isEmpty()) {
      nearestPlayer(world, site, site.entrance()).ifPresent(pos -> hear(world, site, pos));
    }
  }
}
