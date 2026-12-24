package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.deed.VaultRetirement;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultGarrison;
import com.grahambartley.heistcraft.vault.failsafe.VaultRestoration;
import com.grahambartley.heistcraft.vault.failsafe.VaultRestores;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlock;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.roll.InteriorPlans;
import com.grahambartley.heistcraft.vault.roll.RoomSpots;
import com.grahambartley.heistcraft.vault.seal.SealedDoors;
import com.grahambartley.heistcraft.vault.site.StaffRoom;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.vault.site.VaultSocket;
import com.grahambartley.heistcraft.vault.world.InteriorRebuild;
import com.grahambartley.heistcraft.vault.world.VaultRooms;
import com.grahambartley.heistcraft.vault.world.VaultStructure;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructureLiquidSettings;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolElement;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

public final class VaultRerollGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String MOVE_BATCH = "vault-reroll-move";
  private static final String WAIT_BATCH = "vault-reroll-wait";
  private static final String OFF_BATCH = "vault-reroll-off";
  private static final String RETIRED_BATCH = "vault-reroll-retired";
  private static final String DOOR_BATCH = "vault-reroll-door";
  private static final String POST_BATCH = "vault-reroll-post";
  private static final String GONE_BATCH = "vault-reroll-gone";
  private static final String OLD_SAVE_BATCH = "vault-reroll-old-save";
  private static final String POST_SUFFIX = "_post";
  private static final int WAITED = 60;
  private static HeistCraftConfig original;

  @BeforeBatch(batchId = OFF_BATCH)
  public void rerollOff(final ServerWorld world) {
    final ServerConfigService service = ServerConfigHolder.service().orElseThrow();
    original = service.get();
    service.update(original.withHeists(original.heists().withInteriorRerollEnabled(false)));
  }

  @AfterBatch(batchId = OFF_BATCH)
  public void rerollBack(final ServerWorld world) {
    ServerConfigHolder.service().orElseThrow().update(original);
  }

  private static boolean topBoxIn(final ServerWorld world, final BlockBox box) {
    for (final BlockPos pos :
        BlockPos.iterate(
            box.getMinX(),
            box.getMinY(),
            box.getMinZ(),
            box.getMaxX(),
            box.getMaxY(),
            box.getMaxZ())) {
      final BlockState state = world.getBlockState(pos);
      if (state.getBlock() instanceof DepositBoxBlock
          && state.get(DepositBoxBlock.KIND) == DepositBoxKind.TOP) {
        return true;
      }
    }
    return false;
  }

  @GameTest(templateName = TEMPLATE, batchId = MOVE_BATCH, tickLimit = RerolledVault.LIMIT)
  public void aReArmMovesTheVaultRoomAndItsWard(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final RerolledVault rolled = RerolledVault.armedForAMove(world, 0);
    final VaultSocket before =
        rolled.site().sockets().get(RerolledVault.vaultSocket(rolled.site().sockets()));
    final VaultSocket after = rolled.expected().get(RerolledVault.vaultSocket(rolled.expected()));
    VaultRestoration.rearm(world, rolled.site());
    RerolledVault.afterRestore(
        context,
        rolled,
        site -> {
          context.assertTrue(
              site.runs() == rolled.site().runs() + 1, "The re-arm should start the next run");
          context.assertTrue(
              topBoxIn(world, after.box()), "The vault room should stand in its new place");
          context.assertFalse(topBoxIn(world, before.box()), "The old vault room should be gone");
          context.assertTrue(
              site.warded(after.box().getCenter()), "The ward should follow the vault room");
          context.assertFalse(
              site.warded(before.box().getCenter()), "The old room should lose its ward");
          StaffRoomProof.proves(context, "The re-armed waystation ", site);
        });
  }

  @GameTest(
      templateName = TEMPLATE,
      batchId = WAIT_BATCH,
      tickLimit = RerolledVault.LIMIT + (int) VaultRestoration.RETRY_TICKS)
  public void aRerollWaitsUntilNoPlayerIsNearby(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final RerolledVault rolled = RerolledVault.armedForAMove(world, 20);
    final VaultSocket before =
        rolled.site().sockets().get(RerolledVault.vaultSocket(rolled.site().sockets()));
    final VaultSocket after = rolled.expected().get(RerolledVault.vaultSocket(rolled.expected()));
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    player.getAbilities().creativeMode = false;
    final BlockBox bounds = rolled.site().bounds();
    player.refreshPositionAndAngles(
        bounds.getMaxX() + VaultSite.NEARBY - 1.5,
        bounds.getMinY() + 1.0,
        bounds.getCenter().getZ() + 0.5,
        0.0F,
        0.0F);
    VaultRestoration.rearm(world, rolled.site());
    TestWaits.when(
        context,
        RerolledVault.LIMIT / 2,
        () -> onlyTheArmingLeft(world, rolled.site().key()),
        "The rest of the restore should go on while a player is nearby",
        () ->
            context.waitAndRun(
                WAITED,
                () -> {
                  final VaultSite waiting = rolled.rig().site();
                  final long now = world.getTime();
                  context.assertTrue(
                      VaultRestores.of(world).jobs().stream()
                          .anyMatch(job -> job.site() == waiting.key() && job.retryAt() > now),
                      "The re-arm should be put off while a player is nearby");
                  context.assertTrue(
                      waiting.runs() == rolled.site().runs(),
                      "No new run should start while a player is nearby");
                  context.assertTrue(
                      waiting.sockets().equals(rolled.site().sockets()),
                      "Nothing should roll while a player is nearby");
                  world.getServer().getPlayerManager().remove(player);
                  RerolledVault.afterRestore(
                      context,
                      rolled,
                      (int) VaultRestoration.RETRY_TICKS + RerolledVault.LIMIT / 4,
                      site -> {
                        context.assertTrue(
                            topBoxIn(world, after.box()),
                            "The vault room should move once nobody is nearby");
                        context.assertFalse(
                            topBoxIn(world, before.box()), "The old vault room should be gone");
                      });
                }));
  }

  private static boolean onlyTheArmingLeft(final ServerWorld world, final long site) {
    return VaultRestores.of(world).jobs().stream()
        .anyMatch(job -> job.site() == site && job.armsNext());
  }

  @GameTest(templateName = TEMPLATE, batchId = DOOR_BATCH, tickLimit = RerolledVault.LIMIT)
  public void aReArmBuildsTheVaultDoorLockedInTheNewRoom(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final RerolledVault rolled = RerolledVault.armedForAMove(world, 160);
    final BlockBox before =
        rolled.site().sockets().get(RerolledVault.vaultSocket(rolled.site().sockets())).box();
    final BlockBox after =
        rolled.expected().get(RerolledVault.vaultSocket(rolled.expected())).box();
    final List<BlockPos> oldDoors = doorsIn(rolled.site(), before);
    context.assertFalse(oldDoors.isEmpty(), "The old vault room should have a door");
    context.assertTrue(
        oldDoors.stream().allMatch(door -> DoorLocks.store(world).get(door).isPresent()),
        "The old vault door should start locked");
    VaultRestoration.rearm(world, rolled.site());
    RerolledVault.afterRestore(
        context,
        rolled,
        site -> {
          final List<BlockPos> newDoors = doorsIn(site, after);
          context.assertFalse(newDoors.isEmpty(), "The new vault room should have a door");
          for (final BlockPos door : newDoors) {
            context.assertTrue(
                SealedDoors.isSealed(world.getBlockState(door)), "The new door should stand");
            context.assertTrue(
                DoorLocks.store(world).get(door).filter(DoorLock::locked).isPresent(),
                "The new door should be locked");
          }
          for (final BlockPos door : oldDoors) {
            context.assertTrue(
                DoorLocks.store(world).get(door).isEmpty(), "The old door should lose its lock");
            context.assertFalse(
                site.fixtures(VaultFixture.SEALED_DOOR).contains(door),
                "The old door should no longer belong to the site");
          }
        });
  }

  private static List<BlockPos> doorsIn(final VaultSite site, final BlockBox room) {
    return site.fixtures(VaultFixture.SEALED_DOOR).stream().filter(room::contains).toList();
  }

  @GameTest(templateName = TEMPLATE, batchId = POST_BATCH, tickLimit = RerolledVault.LIMIT)
  public void everyKeptPostInARebuiltRoomGetsItsGuard(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final RerolledVault rolled =
        RerolledVault.armedForAMove(world, 180, expected -> keptPosts(world, expected) > 0);
    final int kept = keptPosts(world, rolled.expected());
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    player.getAbilities().creativeMode = false;
    world.getServer().getPlayerManager().remove(player);
    VaultRestoration.rearm(world, rolled.site());
    RerolledVault.afterRestore(
        context,
        rolled,
        site -> {
          final List<BlockPos> posts = postsInRooms(site);
          VaultEvents.ENTERED.invoker().onPlayerAtSite(world, site, player);
          final List<CountingOrderEntity> guards = VaultGarrison.enemies(world, site);
          guards.forEach(guard -> guard.setAiDisabled(true));
          final boolean everyPostManned =
              posts.stream()
                  .allMatch(post -> guards.stream().anyMatch(guard -> guard.post().equals(post)));
          guards.forEach(CountingOrderEntity::discard);
          context.assertTrue(
              posts.size() == kept,
              "The rooms should mark the " + kept + " posts they kept, not " + posts.size());
          context.assertTrue(everyPostManned, "Every kept post should get its guard");
        });
  }

  private static int keptPosts(final ServerWorld world, final List<VaultSocket> sockets) {
    int kept = 0;
    for (final VaultSocket socket : sockets) {
      final RoomSpots spots =
          InteriorPlans.spotsOf(
              world.getStructureTemplateManager().getTemplateOrBlank(socket.template()));
      kept += (int) spots.posts().stream().filter(post -> !socket.cleared().contains(post)).count();
    }
    return kept;
  }

  private static List<BlockPos> postsInRooms(final VaultSite site) {
    final List<BlockPos> posts = new ArrayList<>();
    for (final VaultFixture kind : VaultFixture.values()) {
      if (kind.asString().endsWith(POST_SUFFIX)) {
        site.fixtures(kind).stream()
            .filter(post -> site.sockets().stream().anyMatch(socket -> socket.box().contains(post)))
            .forEach(posts::add);
      }
    }
    return posts;
  }

  @GameTest(templateName = TEMPLATE, batchId = GONE_BATCH, tickLimit = RerolledVault.LIMIT)
  public void aReArmWhoseRoomPoolsAreGoneKeepsItsRooms(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final RerolledVault rolled = RerolledVault.armedForAMove(world, 200);
    final BlockBox vaultRoom =
        rolled.site().sockets().get(RerolledVault.vaultSocket(rolled.site().sockets())).box();
    final VaultSite orphaned =
        rolled
            .site()
            .withSockets(
                rolled.site().sockets().stream()
                    .map(
                        socket ->
                            new VaultSocket(
                                Identifier.of(socket.pool().getNamespace(), "vault_rooms/gone"),
                                socket.template(),
                                socket.pos(),
                                socket.rotation(),
                                socket.box(),
                                socket.pivot(),
                                socket.liquids(),
                                socket.cleared()))
                    .toList());
    VaultSites.of(world).put(orphaned);
    VaultRestoration.rearm(world, orphaned);
    RerolledVault.afterRestore(
        context,
        rolled,
        site -> {
          context.assertTrue(site.runs() == orphaned.runs() + 1, "The vault should still re-arm");
          context.assertTrue(
              site.sockets().equals(orphaned.sockets()), "The rooms should keep their layout");
          context.assertTrue(topBoxIn(world, vaultRoom), "The vault room should stay where it was");
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = GONE_BATCH)
  public void aVaultWhoseRoomPoolsAreGoneGeneratesWithItsAuthoredRooms(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final VaultStructure vault =
        (VaultStructure)
            world
                .getRegistryManager()
                .get(RegistryKeys.STRUCTURE)
                .get(Identifier.of(HeistCraft.MOD_ID, RerolledVault.STRUCTURE));
    final List<StructurePiece> authored =
        List.of(
            new PoolStructurePiece(
                world.getStructureTemplateManager(),
                StructurePoolElement.ofSingle(HeistCraft.MOD_ID + ":vault_rooms/gone/hall")
                    .apply(StructurePool.Projection.RIGID),
                BlockPos.ORIGIN,
                0,
                BlockRotation.NONE,
                new BlockBox(0, 0, 0, 4, 4, 4),
                StructureLiquidSettings.IGNORE_WATERLOGGING));
    final List<StructurePiece> built =
        vault.rolledOrAuthored(
            authored,
            world.getRegistryManager(),
            world.getStructureTemplateManager(),
            world.getSeed(),
            new ChunkPos(RerolledVault.FAR, RerolledVault.FAR));
    context.assertTrue(built.equals(authored), "The vault should keep its authored rooms");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = RETIRED_BATCH, tickLimit = RerolledVault.LIMIT)
  public void aVaultRetiredBeforeItsReArmStaysRetired(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final RerolledVault rolled = RerolledVault.armedForAMove(world, 220);
    VaultRestoration.rearm(world, rolled.site());
    VaultRetirement.abandon(world, rolled.site());
    RerolledVault.afterRestore(
        context,
        rolled,
        site -> {
          context.assertTrue(site.run().retired(), "The vault should stay retired");
          context.assertTrue(
              site.runs() == rolled.site().runs(), "A retired vault should not start a new run");
          context.assertTrue(
              site.sockets().equals(rolled.site().sockets()),
              "A retired vault should keep its rooms");
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = OFF_BATCH, tickLimit = RerolledVault.LIMIT)
  public void withRerollOffAReArmKeepsTheLayout(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final RerolledVault rolled = RerolledVault.armedForAMove(world, 60);
    VaultRestoration.rearm(world, rolled.site());
    RerolledVault.afterRestore(
        context,
        rolled,
        site ->
            context.assertTrue(
                site.sockets().equals(rolled.site().sockets()), "The layout should stay"));
  }

  @GameTest(templateName = TEMPLATE, batchId = OLD_SAVE_BATCH, tickLimit = RerolledVault.LIMIT)
  public void anOlderSaveThatReArmsUnvisitedFindsAllItsStaffRooms(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final RerolledVault rolled = RerolledVault.armedForAMove(world, 380);
    final VaultSites sites = VaultSites.of(world);
    final Set<StaffRoom> rooms =
        Set.copyOf(InteriorRebuild.reroll(world, rolled.site()).staffRooms());
    VaultRooms.forget();
    VaultRooms.of(world, rolled.site().withStaffRooms(List.of()));
    sites.put(rolled.site().withStaffRooms(List.of()));
    InteriorRebuild.reroll(world, sites.latest(rolled.site()));
    final VaultSite visited = VaultRooms.of(world, sites.latest(rolled.site()));
    context.assertTrue(
        Set.copyOf(visited.staffRooms()).equals(rooms),
        "The first visit should find every staff room, in the rolled rooms and out of them");
    rolled.rig().remove();
    context.complete();
  }
}
