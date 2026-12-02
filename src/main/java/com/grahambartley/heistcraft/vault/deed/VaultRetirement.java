package com.grahambartley.heistcraft.vault.deed;

import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.failsafe.VaultRestoration;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.ChunkPos;

public final class VaultRetirement {

  private static final int TICKET_RADIUS = 2;
  private static final int TICKET_TICKS = 40;
  private static final ChunkTicketType<ChunkPos> TICKET =
      ChunkTicketType.create(
          "heistcraft_retirement", Comparator.comparingLong(ChunkPos::toLong), TICKET_TICKS);

  private VaultRetirement() {}

  public static void register() {
    ServerTickEvents.END_WORLD_TICK.register(VaultRetirement::step);
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> DeedItem.forgetConfirmations());
  }

  public static void retire(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    retire(world, site, Optional.of(player.getUuid()));
  }

  public static void abandon(final ServerWorld world, final VaultSite site) {
    final VaultSite calmed =
        VaultSites.of(world)
            .updateRun(
                site.key(),
                run -> run.withHeat(0, HeatBand.QUIET).withFailsafe(VaultRun.NO_FAILSAFE, 0, 0L));
    VaultRestoration.afterFailsafe(world, calmed);
    retire(world, calmed, Optional.empty());
  }

  private static void retire(
      final ServerWorld world, final VaultSite site, final Optional<UUID> owner) {
    final VaultSite retired = VaultSites.of(world).updateRun(site.key(), VaultRun::asRetired);
    final BlockBox bounds = retired.bounds();
    VaultRetirements.of(world)
        .save(
            RetirementJob.over(
                retired.key(),
                owner,
                bounds.getMinX(),
                bounds.getMinZ(),
                bounds.getMaxX(),
                bounds.getMaxZ()));
    VaultEvents.RETIRED.invoker().onSiteChanged(world, retired);
  }

  private static void step(final ServerWorld world) {
    if (VaultSites.of(world).isEmpty()) {
      return;
    }
    final VaultRetirements retirements = VaultRetirements.of(world);
    retirements
        .next()
        .ifPresent(
            job -> {
              final Optional<VaultSite> site = VaultSites.of(world).byKey(job.site());
              if (site.isEmpty()) {
                retirements.save(new RetirementJob(job.site(), job.owner(), List.of()));
                return;
              }
              final ChunkPos chunk = job.next();
              if (world.isChunkLoaded(chunk.x, chunk.z)) {
                RetirementSweep.sweep(
                    world, world.getChunk(chunk.x, chunk.z), site.get(), job.owner());
                retirements.save(job.advanced());
              } else {
                world.getChunkManager().addTicket(TICKET, chunk, TICKET_RADIUS, chunk);
              }
            });
  }
}
