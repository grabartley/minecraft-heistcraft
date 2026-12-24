package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.config.CrewShares;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.crew.Crews;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.network.ServerPlayerEntity;

public record CrewTake(int percent, int secondsLeft) {

  public static final int FULL_PERCENT = 100;
  public static final CrewTake FULL = new CrewTake(FULL_PERCENT, 0);

  public static CrewTake of(
      final VaultRun run,
      final UUID player,
      final Collection<UUID> members,
      final CrewShares shares) {
    final Set<UUID> team = teamOf(run, player, members);
    final int secondsLeft =
        team.size() > 1 ? Math.max(0, VaultRun.EARNING_SECONDS - run.wardSecondsOf(player)) : 0;
    return new CrewTake(shares.percentFor(run.crewSize(team)), secondsLeft);
  }

  public static CrewTake of(final VaultRun run, final ServerPlayerEntity player) {
    return of(run, player.getUuid(), membersWith(player), shares());
  }

  static Set<UUID> teamOf(final VaultRun run, final ServerPlayerEntity player) {
    return teamOf(run, player.getUuid(), membersWith(player));
  }

  private static Set<UUID> teamOf(
      final VaultRun run, final UUID player, final Collection<UUID> members) {
    final Set<UUID> team = new HashSet<>(run.teamOf(player));
    team.addAll(members);
    return team;
  }

  private static Collection<UUID> membersWith(final ServerPlayerEntity player) {
    return Crews.of(player.getServer()).roster().membersWith(player.getUuid());
  }

  private static CrewShares shares() {
    return ServerConfigHolder.current().heists().crewShares();
  }

  public boolean earned() {
    return secondsLeft == 0;
  }
}
