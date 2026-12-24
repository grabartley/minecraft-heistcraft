package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.result.HeistBonus;
import com.grahambartley.heistcraft.vault.result.HeistResult;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

final class HeistResults {

  private HeistResults() {}

  static HeistResult judge(
      final ServerWorld world, final VaultSite site, final ServerPlayerEntity player) {
    return HeistResult.of(
        site.run(),
        player.getUuid(),
        CrewTake.teamOf(site.run(), player),
        lootBoxes(world, site),
        world.getTime());
  }

  private static List<BlockPos> lootBoxes(final ServerWorld world, final VaultSite site) {
    return site.fixtures(VaultFixture.DEPOSIT_BOX).stream()
        .filter(
            box ->
                world
                    .getBlockState(box)
                    .getOrEmpty(DepositBoxBlock.KIND)
                    .filter(DepositBoxKind::countsTowardAllTheLoot)
                    .isPresent())
        .toList();
  }

  static HeistResult withBonuses(
      final ServerWorld world,
      final VaultSite site,
      final ServerPlayerEntity player,
      final HeistResult judged) {
    final int taken = site.run().deedsOf(player.getUuid()).emeralds();
    final List<HeistBonus> bonuses = new ArrayList<>();
    VaultEvents.BONUSES
        .invoker()
        .addBonuses(
            world,
            site,
            player,
            judged,
            (kind, percent) -> bonuses.add(HeistBonus.on(taken, kind, percent)));
    return judged.paid(taken, bonuses);
  }
}
