package com.grahambartley.heistcraft.village.theft;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.time.WorldStopwatch;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public final class VillageClock {

  private static final int TICKS_PER_SECOND = 20;
  private static final WorldStopwatch STOPWATCH = new WorldStopwatch();

  private VillageClock() {}

  static void register() {
    ServerTickEvents.END_SERVER_TICK.register(
        server -> {
          if (server.getTicks() % TICKS_PER_SECOND == 0) {
            pass(server, STOPWATCH.lap(server.getOverworld()));
          }
        });
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> STOPWATCH.reset());
  }

  public static void pass(final MinecraftServer server, final long ticks) {
    for (final ServerWorld world : server.getWorlds()) {
      final VillageRecords records = VillageRecords.of(world);
      records.all().forEach(record -> pass(world, records, record, ticks));
    }
  }

  private static void pass(
      final ServerWorld world,
      final VillageRecords records,
      final VillageRecord before,
      final long ticks) {
    final int fadePerDay = ServerConfigHolder.current().jobs().grudgeFadePerDay();
    final Village village = before.village();
    final VillageRecord after = records.change(village, record -> record.passed(ticks, fadePerDay));
    for (final Map.Entry<UUID, Grudge> held : after.grudges().entrySet()) {
      final ServerPlayerEntity player =
          world.getServer().getPlayerManager().getPlayer(held.getKey());
      if (player == null) {
        continue;
      }
      if (before.against(held.getKey()).angersGolems() && !held.getValue().angersGolems()) {
        VillageGolems.of(world, village).forEach(golem -> VillageGolems.standDown(golem, player));
      }
      if (held.getValue().isForgiven()) {
        VillageNotices.tell(player, VillageNotice.FORGIVEN);
        records.change(village, record -> record.forgetting(player.getUuid()));
      }
    }
  }
}
