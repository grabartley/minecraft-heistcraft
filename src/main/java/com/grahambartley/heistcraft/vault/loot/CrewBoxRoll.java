package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.crew.Crews;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

final class CrewBoxRoll {

  private CrewBoxRoll() {}

  static void hold(
      final ServerWorld world,
      final VaultSite site,
      final BlockPos pos,
      final DepositBoxBlockEntity box,
      final ServerPlayerEntity opener) {
    for (final ServerPlayerEntity member : sharers(world, site, opener)) {
      final UUID id = member.getUuid();
      box.hold(
          id,
          VaultLootRoll.roll(
              world, site, pos, DepositBoxKind.CREW, member, id, CrewTake.FULL_PERCENT));
    }
  }

  private static Set<ServerPlayerEntity> sharers(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity opener) {
    final Set<ServerPlayerEntity> sharers = new LinkedHashSet<>(Set.of(opener));
    final Set<UUID> crew =
        Set.copyOf(Crews.of(world.getServer()).roster().membersWith(opener.getUuid()));
    sharers.addAll(
        world.getPlayers(
            player -> crew.contains(player.getUuid()) && site.warded(player.getBlockPos())));
    return sharers;
  }
}
