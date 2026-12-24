package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class PrizeRolling {

  public static final int REACH = 16;

  private PrizeRolling() {}

  public static void second(final ServerWorld world, final VaultSite site) {
    final List<ServerPlayerEntity> near =
        world.getPlayers(
            player ->
                !VaultWards.isExempt(player)
                    && site.bounds().expand(REACH).contains(player.getBlockPos()));
    if (near.isEmpty()) {
      return;
    }
    for (final BlockPos pos : site.fixtures(VaultFixture.DEPOSIT_BOX)) {
      final List<ServerPlayerEntity> reached =
          near.stream().filter(player -> reaches(pos, player.getPos())).toList();
      if (!reached.isEmpty()
          && world.isChunkLoaded(pos)
          && world.getBlockEntity(pos) instanceof DepositBoxBlockEntity box
          && box.isUnlockedPrize()) {
        reached.forEach(player -> readyFor(world, site, box, player));
      }
    }
  }

  static boolean reaches(final BlockPos box, final Vec3d player) {
    return Vec3d.ofCenter(box).squaredDistanceTo(player) <= REACH * REACH;
  }

  static void unlocked(
      final ServerWorld world, final DepositBoxBlockEntity box, final ServerPlayerEntity picker) {
    if (box.isUnlockedPrize() && !VaultWards.isExempt(picker)) {
      VaultSites.of(world)
          .activeAt(box.getPos())
          .ifPresent(site -> readyFor(world, site, box, picker));
    }
  }

  private static void readyFor(
      final ServerWorld world,
      final VaultSite site,
      final DepositBoxBlockEntity box,
      final ServerPlayerEntity player) {
    if (box.share(ownerFor(player)).isEmpty()) {
      hold(world, site, box, player);
    }
  }

  static PrizeRoll hold(
      final ServerWorld world,
      final VaultSite site,
      final DepositBoxBlockEntity box,
      final ServerPlayerEntity player) {
    final UUID owner = ownerFor(player);
    return box.prize(owner)
        .orElseGet(
            () -> box.holdPrize(owner, PrizeRoll.of(world, site, box.getPos(), player, owner)));
  }

  static UUID ownerFor(final ServerPlayerEntity player) {
    return ServerConfigHolder.current().vaults().perPlayerLoot()
        ? player.getUuid()
        : DepositBoxBlockEntity.SHARED_SHARE;
  }
}
