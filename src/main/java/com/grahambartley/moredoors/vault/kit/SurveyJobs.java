package com.grahambartley.moredoors.vault.kit;

import com.grahambartley.moredoors.vault.VaultType;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

public final class SurveyJobs {

  private static final String READING_KEY = "more-doors.survey_map.reading";
  private static final long BUDGET_NANOS = 2_000_000L;
  private static final Map<UUID, SurveyJob> RUNNING = new LinkedHashMap<>();

  private SurveyJobs() {}

  static void register() {
    ServerTickEvents.END_SERVER_TICK.register(SurveyJobs::tick);
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> RUNNING.clear());
  }

  static void begin(
      final ServerWorld world, final ServerPlayerEntity holder, final VaultType type) {
    if (RUNNING.containsKey(holder.getUuid())) {
      return;
    }
    RUNNING.put(
        holder.getUuid(), SurveyJob.start(world, holder.getUuid(), holder.getBlockPos(), type));
    holder.sendMessage(Text.translatable(READING_KEY), true);
  }

  private static void tick(final MinecraftServer server) {
    final long stopAt = System.nanoTime() + BUDGET_NANOS;
    final Iterator<Map.Entry<UUID, SurveyJob>> jobs = RUNNING.entrySet().iterator();
    while (jobs.hasNext()) {
      final Map.Entry<UUID, SurveyJob> entry = jobs.next();
      final SurveyJob job = entry.getValue();
      final ServerPlayerEntity holder = server.getPlayerManager().getPlayer(entry.getKey());
      if (holder == null || holder.getServerWorld() != job.world()) {
        jobs.remove();
      } else if (work(job, stopAt)) {
        jobs.remove();
        SurveyCharts.deliver(job.world(), holder, job.type(), job.best());
      }
    }
  }

  private static boolean work(final SurveyJob job, final long stopAt) {
    do {
      job.probe();
    } while (!job.isOver() && System.nanoTime() < stopAt);
    return job.isOver();
  }
}
