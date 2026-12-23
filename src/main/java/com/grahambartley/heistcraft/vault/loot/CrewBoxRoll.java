package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.crew.CrewRoster;
import com.grahambartley.heistcraft.crew.Crews;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

final class CrewBoxRoll {

  private CrewBoxRoll() {}

  static boolean hold(
      final ServerWorld world,
      final VaultSite site,
      final BlockPos pos,
      final DepositBoxBlockEntity box,
      final ServerPlayerEntity opener) {
    if (VaultWards.isExempt(opener)) {
      holdFor(world, site, pos, box, opener);
      return true;
    }
    final Set<UUID> team = team(world, site, box, opener);
    if (box.isTeamRolled() || !team.contains(opener.getUuid())) {
      return false;
    }
    final Set<ServerPlayerEntity> sharers = new LinkedHashSet<>(Set.of(opener));
    sharers.addAll(
        world.getPlayers(
            player -> team.contains(player.getUuid()) && site.warded(player.getBlockPos())));
    for (final ServerPlayerEntity member : sharers) {
      if (box.share(member.getUuid()).isEmpty()) {
        holdFor(world, site, pos, box, member);
      }
    }
    box.markTeamRolled();
    return true;
  }

  private static void holdFor(
      final ServerWorld world,
      final VaultSite site,
      final BlockPos pos,
      final DepositBoxBlockEntity box,
      final ServerPlayerEntity member) {
    final UUID id = member.getUuid();
    box.hold(
        id,
        VaultLootRoll.roll(
            world, site, pos, DepositBoxKind.CREW, member, id, CrewTake.FULL_PERCENT));
  }

  private static Set<UUID> team(
      final ServerWorld world,
      final VaultSite site,
      final DepositBoxBlockEntity box,
      final ServerPlayerEntity opener) {
    final Set<UUID> hands =
        box.unlockedBy().isEmpty() ? Set.of(opener.getUuid()) : box.unlockedBy();
    final CrewRoster roster = Crews.of(world.getServer()).roster();
    final Set<UUID> team = new HashSet<>();
    for (final UUID hand : hands) {
      team.addAll(site.run().teamOf(hand));
      team.addAll(roster.membersWith(hand));
    }
    return team;
  }
}
