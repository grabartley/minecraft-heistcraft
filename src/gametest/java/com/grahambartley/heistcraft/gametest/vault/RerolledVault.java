package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.vault.failsafe.VaultRestores;
import com.grahambartley.heistcraft.vault.site.SiteChunks;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.vault.site.VaultSocket;
import com.grahambartley.heistcraft.vault.world.InteriorRebuild;
import com.grahambartley.heistcraft.vault.world.PendingRoomRescues;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;

record RerolledVault(VaultStructureRig rig, VaultSite site, List<VaultSocket> expected) {

  static final String STRUCTURE = "waystation_plains";
  private static final String START_POOL = "vault/waystation/plains/cabin";
  static final int FAR = 1_700_000;
  static final int LIMIT = 400;
  private static final int MOST_RUNS = 64;
  private static final int ENTRANCE_REACH = 3;
  static final int NEVER_DESPAWNS = Short.MIN_VALUE;

  static int vaultSocket(final List<VaultSocket> sockets) {
    for (int index = 0; index < sockets.size(); index++) {
      if (sockets.get(index).holdsVaultRoom()) {
        return index;
      }
    }
    throw new IllegalStateException("A Waystation must hold one vault room");
  }

  static RerolledVault armedForAMove(final ServerWorld world, final int offset) {
    return armedForAMove(world, offset, expected -> true);
  }

  static RerolledVault armedForAMove(
      final ServerWorld world, final int offset, final Predicate<List<VaultSocket>> wanted) {
    final VaultStructureRig rig =
        VaultStructureRig.build(
            world, STRUCTURE, START_POOL, new ChunkPos(FAR + offset, FAR), 150, 1L);
    final VaultSite built = rig.adoptAll();
    final int place = vaultSocket(built.sockets());
    VaultSite site = built;
    for (int run = 1; run <= MOST_RUNS; run++) {
      final VaultSite next = site.rearmed();
      final List<VaultSocket> expected = InteriorRebuild.rolledSockets(world, next);
      if (vaultSocket(expected) != place && wanted.test(expected)) {
        VaultSites.of(world).put(site);
        return new RerolledVault(rig, site, expected);
      }
      site = next;
    }
    throw new IllegalStateException("No run in " + MOST_RUNS + " moved the vault room as wanted");
  }

  static Vec3d openFloor(final ServerWorld world, final BlockBox room) {
    for (final BlockPos pos :
        BlockPos.iterate(
            room.getMinX() + 1,
            room.getMinY() + 1,
            room.getMinZ() + 1,
            room.getMaxX() - 1,
            room.getMaxY() - 1,
            room.getMaxZ() - 1)) {
      if (world.getBlockState(pos).isAir()
          && world.getBlockState(pos.up()).isAir()
          && world.getBlockState(pos.down()).isSolidBlock(world, pos.down())) {
        return Vec3d.ofBottomCenter(pos);
      }
    }
    throw new IllegalStateException("No open floor in " + room);
  }

  static void afterRestore(
      final TestContext context, final RerolledVault rolled, final Consumer<VaultSite> check) {
    afterRestore(context, rolled, LIMIT - 40, check);
  }

  static void afterRestore(
      final TestContext context,
      final RerolledVault rolled,
      final int budget,
      final Consumer<VaultSite> check) {
    final ServerWorld world = context.getWorld();
    TestWaits.when(
        context,
        budget,
        () -> {
          SiteChunks.hold(world, rolled.site());
          return !VaultRestores.of(world).isRunning(rolled.site().key())
              && !PendingRoomRescues.of(world).isWaitingFor(rolled.site().key());
        },
        "The re-arm walk and its rescues should finish",
        () -> {
          try {
            check.accept(rolled.rig().site());
          } finally {
            rolled.rig().remove();
          }
          context.complete();
        });
  }

  static boolean neverDespawns(final List<ItemEntity> items) {
    return items.stream().allMatch(item -> item.getItemAge() == NEVER_DESPAWNS);
  }

  static List<ItemEntity> atEntrance(
      final ServerWorld world, final VaultSite site, final Item item) {
    return world.getEntitiesByClass(
        ItemEntity.class,
        new Box(site.entrance()).expand(ENTRANCE_REACH),
        entity -> entity.getStack().isOf(item));
  }
}
