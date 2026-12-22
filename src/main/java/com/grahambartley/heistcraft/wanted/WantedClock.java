package com.grahambartley.heistcraft.wanted;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.block.Block;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.GlobalPos;

public final class WantedClock {

  public static final TagKey<Block> SAFE_HOUSE_BEDS =
      TagKey.of(RegistryKeys.BLOCK, Identifier.of(HeistCraft.MOD_ID, "safe_house_beds"));

  private static final Set<UUID> RESTED = new HashSet<>();
  private static Optional<Sample> last = Optional.empty();

  private WantedClock() {}

  static void register() {
    ServerLifecycleEvents.SERVER_STOPPED.register(
        server -> {
          RESTED.clear();
          last = Optional.empty();
        });
  }

  public static void second(final MinecraftServer server, final boolean counts) {
    final Sample now = Sample.of(server.getOverworld());
    final long passed = last.map(now::since).orElse(0L);
    last = Optional.of(now);
    if (counts) {
      pass(server, passed);
    }
  }

  public static void pass(final MinecraftServer server, final long ticks) {
    final long perLevel =
        ServerConfigHolder.current().wanted().wantedDecayDays() * WantedFade.TICKS_PER_DAY;
    final WantedRecords records = WantedRecords.of(server);
    for (final UUID id : records.wanted()) {
      final ServerPlayerEntity player = server.getPlayerManager().getPlayer(id);
      if (player == null) {
        records.change(id, record -> record.passed(WantedFade.faded(ticks, false), perLevel));
        continue;
      }
      final long faded = WantedFade.faded(ticks, isLyingLow(player, records.of(id)));
      WantedLevels.change(player, record -> record.passed(faded, perLevel));
    }
  }

  private static boolean isLyingLow(final ServerPlayerEntity player, final WantedRecord record) {
    final boolean restsNow =
        player
            .getSleepingPosition()
            .filter(bed -> player.getWorld().getBlockState(bed).isIn(SAFE_HOUSE_BEDS))
            .isPresent();
    final boolean restedBefore = RESTED.remove(player.getUuid());
    if (restsNow) {
      RESTED.add(player.getUuid());
    }
    return restsNow
        || restedBefore
        || record.raisedAt().filter(at -> isFar(player, at)).isPresent();
  }

  private static boolean isFar(final ServerPlayerEntity player, final GlobalPos raisedAt) {
    final ServerWorld there = player.getServer().getWorld(raisedAt.dimension());
    return there != null
        && WantedFade.isFar(
            raisedAt.pos(),
            there.getDimension().coordinateScale(),
            player.getBlockPos(),
            player.getServerWorld().getDimension().coordinateScale());
  }

  private record Sample(long time, long timeOfDay) {

    static Sample of(final ServerWorld world) {
      return new Sample(world.getTime(), world.getTimeOfDay());
    }

    long since(final Sample before) {
      return WantedFade.passed(time - before.time, timeOfDay - before.timeOfDay);
    }
  }
}
