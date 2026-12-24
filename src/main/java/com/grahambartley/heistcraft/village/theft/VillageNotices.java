package com.grahambartley.heistcraft.village.theft;

import com.grahambartley.heistcraft.sound.SoundPlayer;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

final class VillageNotices {

  private static final Map<UUID, NoticeQueue> QUEUES = new HashMap<>();

  private VillageNotices() {}

  static void register() {
    ServerTickEvents.END_SERVER_TICK.register(VillageNotices::tick);
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> QUEUES.clear());
  }

  static void tell(final ServerPlayerEntity player, final VillageNotice notice) {
    QUEUES.computeIfAbsent(player.getUuid(), id -> new NoticeQueue()).add(notice);
  }

  private static void tick(final MinecraftServer server) {
    QUEUES
        .entrySet()
        .removeIf(
            waiting -> {
              final ServerPlayerEntity player =
                  server.getPlayerManager().getPlayer(waiting.getKey());
              if (player == null) {
                return true;
              }
              waiting
                  .getValue()
                  .tick()
                  .ifPresent(
                      notice -> {
                        player.sendMessage(notice.text(), true);
                        SoundPlayer.shared().toPlayer(player, notice.cue());
                      });
              return waiting.getValue().isDone();
            });
  }
}
