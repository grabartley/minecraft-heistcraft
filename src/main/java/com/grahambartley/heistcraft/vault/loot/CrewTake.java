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

  public static final int WARD_SECONDS = 60;
  public static final int FULL_PERCENT = 100;
  public static final CrewTake FULL = new CrewTake(FULL_PERCENT, 0);

  public static CrewTake of(
      final VaultRun run,
      final UUID player,
      final Collection<UUID> members,
      final CrewShares shares) {
    final Set<UUID> team = new HashSet<>(run.teamOf(player));
    team.addAll(members);
    final int counted =
        (int) team.stream().filter(member -> run.wardSecondsOf(member) >= WARD_SECONDS).count();
    final int secondsLeft =
        team.size() > 1 ? Math.max(0, WARD_SECONDS - run.wardSecondsOf(player)) : 0;
    return new CrewTake(shares.percentFor(Math.max(1, counted)), secondsLeft);
  }

  public static CrewTake of(final VaultRun run, final ServerPlayerEntity player) {
    final UUID id = player.getUuid();
    return of(
        run,
        id,
        Crews.of(player.getServer()).roster().membersWith(id),
        ServerConfigHolder.current().heists().crewShares());
  }

  public boolean earned() {
    return secondsLeft == 0;
  }
}
