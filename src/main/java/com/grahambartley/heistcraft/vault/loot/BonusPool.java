package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class BonusPool {

  private static final long SALT = 0x2545F4914F6CDD1DL;

  private BonusPool() {}

  public static boolean due(final VaultRun run, final DepositBoxKind kind, final UUID owner) {
    final boolean pays =
        switch (kind) {
          case BONUS -> true;
          case LOCKER -> run.band().atLeast(HeatBand.ALARM);
          case ORDINARY, TOP, RESCUE, CREW -> false;
        };
    return pays && !run.paidBonus(owner);
  }

  public static List<ItemStack> claim(
      final ServerWorld world,
      final VaultSite site,
      final BlockPos box,
      final DepositBoxKind kind,
      final ServerPlayerEntity player,
      final UUID owner,
      final int percent) {
    if (!due(site.run(), kind, owner)) {
      return List.of();
    }
    VaultSites.of(world).updateRun(site.key(), run -> run.withBonusPaid(owner));
    return roll(world, site, box, player, owner, percent);
  }

  public static List<ItemStack> roll(
      final ServerWorld world,
      final VaultSite site,
      final BlockPos box,
      final ServerPlayerEntity player,
      final UUID owner,
      final int percent) {
    final List<ItemStack> rolled =
        world
            .getServer()
            .getReloadableRegistries()
            .getLootTable(VaultTables.bonusFor(site.type()))
            .generateLoot(
                VaultLootContexts.box(
                    world, Vec3d.ofCenter(box), player, percent, Optional.empty()),
                ShareSeed.of(site.key(), site.runs(), SALT, owner));
    rolled.forEach(StolenStamp::stampLoot);
    return rolled;
  }
}
