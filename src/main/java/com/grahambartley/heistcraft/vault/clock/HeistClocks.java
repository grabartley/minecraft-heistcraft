package com.grahambartley.heistcraft.vault.clock;

import com.grahambartley.heistcraft.crew.CrewRoster;
import com.grahambartley.heistcraft.crew.Crews;
import com.grahambartley.heistcraft.lock.LockUseEvents;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class HeistClocks {

  private static final long TICKS_PER_DAY = 24000L;

  private HeistClocks() {}

  public static void register() {
    LockUseEvents.OPENED.register(HeistClocks::start);
  }

  public static void start(final ServerWorld world, final BlockPos pos, final PlayerEntity opener) {
    start(world, pos, List.of(opener.getUuid()));
  }

  public static void start(
      final ServerWorld world, final BlockPos pos, final Collection<UUID> openers) {
    final VaultSites sites = VaultSites.of(world);
    final Optional<VaultSite> site = sites.activeAt(pos);
    final Set<UUID> crews = crewsOf(world.getServer(), openers);
    if (site.isEmpty() || site.get().run().clocks().keySet().containsAll(crews)) {
      return;
    }
    sites.updateRun(
        site.get().key(),
        run ->
            run.withClocksStarted(crews, online(world.getServer()), world.getTime(), today(world)));
  }

  public static void second(final ServerWorld world, final VaultSite site) {
    if (!site.run().clocks().isEmpty()) {
      final Set<UUID> online = online(world.getServer());
      VaultSites.of(world)
          .updateRun(site.key(), run -> run.withClocksCounted(online, world.getTime()));
    }
  }

  static Set<UUID> online(final MinecraftServer server) {
    return server.getPlayerManager().getPlayerList().stream()
        .map(ServerPlayerEntity::getUuid)
        .collect(Collectors.toSet());
  }

  private static long today(final ServerWorld world) {
    return world.getTimeOfDay() / TICKS_PER_DAY;
  }

  private static Set<UUID> crewsOf(final MinecraftServer server, final Collection<UUID> openers) {
    final CrewRoster roster = Crews.of(server).roster();
    final Set<UUID> crews = new HashSet<>();
    for (final UUID opener : openers) {
      final ServerPlayerEntity player = server.getPlayerManager().getPlayer(opener);
      if (player != null && !VaultWards.isExempt(player)) {
        crews.addAll(roster.membersWith(opener));
      }
    }
    return crews;
  }
}
