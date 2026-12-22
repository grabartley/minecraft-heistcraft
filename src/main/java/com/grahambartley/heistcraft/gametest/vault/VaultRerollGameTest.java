package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.mixin.ItemEntityAccessor;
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
import com.grahambartley.heistcraft.vault.site.SiteChunks;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.vault.site.VaultSocket;
import com.grahambartley.heistcraft.vault.world.InteriorRebuild;
import com.grahambartley.heistcraft.vault.world.PendingRoomRescues;
import com.grahambartley.heistcraft.vault.world.VaultStructure;
import com.grahambartley.shared.chunks.ChunkEntities;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.AllayEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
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
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;

public final class VaultRerollGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String MOVE_BATCH = "vault-reroll-move";
  private static final String WAIT_BATCH = "vault-reroll-wait";
  private static final String DROP_BATCH = "vault-reroll-drop";
  private static final String OWNER_BATCH = "vault-reroll-owner";
  private static final String OFF_BATCH = "vault-reroll-off";
  private static final String THROWER_BATCH = "vault-reroll-thrower";
  private static final String STASH_BATCH = "vault-reroll-stash";
  private static final String RETIRED_BATCH = "vault-reroll-retired";
  private static final String DOOR_BATCH = "vault-reroll-door";
  private static final String POST_BATCH = "vault-reroll-post";
  private static final String GONE_BATCH = "vault-reroll-gone";
  private static final String LATE_BATCH = "vault-reroll-late";
  private static final String HIDDEN_BATCH = "vault-reroll-hidden";
  private static final String POST_SUFFIX = "_post";
  private static final String STRUCTURE = "waystation_plains";
  private static final String START_POOL = "vault/waystation/plains/cabin";
  private static final int FAR = 1_700_000;
  private static final int LIMIT = 400;
  private static final int WAITED = 60;
  private static final int MOST_RUNS = 64;
  private static final int ENTRANCE_REACH = 3;
  private static final int NEVER_DESPAWNS = Short.MIN_VALUE;
  private static HeistCraftConfig original;

  private record Rolled(VaultStructureRig rig, VaultSite site, List<VaultSocket> expected) {}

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

  private static int vaultSocket(final List<VaultSocket> sockets) {
    for (int index = 0; index < sockets.size(); index++) {
      if (sockets.get(index).holdsVaultRoom()) {
        return index;
      }
    }
    throw new IllegalStateException("A Waystation must hold one vault room");
  }

  private static Rolled armedForAMove(final ServerWorld world, final int offset) {
    return armedForAMove(world, offset, expected -> true);
  }

  private static Rolled armedForAMove(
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
        return new Rolled(rig, site, expected);
      }
      site = next;
    }
    throw new IllegalStateException("No run in " + MOST_RUNS + " moved the vault room as wanted");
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

  private static Vec3d openFloor(final ServerWorld world, final BlockBox room) {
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

  private static void afterRestore(
      final TestContext context, final Rolled rolled, final Consumer<VaultSite> check) {
    afterRestore(context, rolled, LIMIT - 40, check);
  }

  private static void afterRestore(
      final TestContext context,
      final Rolled rolled,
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

  @GameTest(templateName = TEMPLATE, batchId = MOVE_BATCH, tickLimit = LIMIT)
  public void aReArmMovesTheVaultRoomAndItsWard(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final Rolled rolled = armedForAMove(world, 0);
    final VaultSocket before = rolled.site().sockets().get(vaultSocket(rolled.site().sockets()));
    final VaultSocket after = rolled.expected().get(vaultSocket(rolled.expected()));
    VaultRestoration.rearm(world, rolled.site());
    afterRestore(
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
        });
  }

  @GameTest(
      templateName = TEMPLATE,
      batchId = WAIT_BATCH,
      tickLimit = LIMIT + (int) VaultRestoration.RETRY_TICKS)
  public void aRerollWaitsUntilNoPlayerIsNearby(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final Rolled rolled = armedForAMove(world, 20);
    final VaultSocket before = rolled.site().sockets().get(vaultSocket(rolled.site().sockets()));
    final VaultSocket after = rolled.expected().get(vaultSocket(rolled.expected()));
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
        LIMIT / 2,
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
                  afterRestore(
                      context,
                      rolled,
                      (int) VaultRestoration.RETRY_TICKS + LIMIT / 4,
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

  @GameTest(templateName = TEMPLATE, batchId = DROP_BATCH, tickLimit = LIMIT)
  public void droppedItemsInARebuiltRoomMoveToTheEntrance(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final Rolled rolled = armedForAMove(world, 40);
    final ServerPlayerEntity owner = context.createMockCreativeServerPlayerInWorld();
    final BlockBox room = rolled.site().sockets().getFirst().box();
    final Vec3d inside = openFloor(world, room);
    final ItemEntity dropped =
        new ItemEntity(world, inside.x, inside.y, inside.z, new ItemStack(Items.NAUTILUS_SHELL));
    dropped.setThrower(owner);
    world.spawnEntity(dropped);
    VaultRestoration.rearm(world, rolled.site());
    afterRestore(
        context,
        rolled,
        site -> {
          final List<ItemEntity> left =
              world.getEntitiesByClass(
                  ItemEntity.class,
                  Box.from(room),
                  item -> item.getStack().isOf(Items.NAUTILUS_SHELL));
          final List<ItemEntity> moved = atEntrance(world, site, Items.NAUTILUS_SHELL);
          moved.forEach(ItemEntity::discard);
          left.forEach(ItemEntity::discard);
          final boolean owned =
              moved.size() == 1
                  && owner
                      .getUuid()
                      .equals(((ItemEntityAccessor) moved.getFirst()).heistCraft$pickupOwner());
          world.getServer().getPlayerManager().remove(owner);
          context.assertTrue(left.isEmpty(), "Nothing dropped should stay in a rebuilt room");
          context.assertTrue(moved.size() == 1, "The item should wait at the entrance");
          context.assertTrue(owned, "Only the player who dropped it should be able to pick it up");
          context.assertTrue(neverDespawns(moved), "The item should not despawn while it waits");
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = OWNER_BATCH, tickLimit = LIMIT)
  public void anItemWaitingForItsOwnerKeepsItsOwner(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final Rolled rolled = armedForAMove(world, 80);
    final UUID owner = UUID.randomUUID();
    final Vec3d inside = openFloor(world, rolled.site().sockets().getFirst().box());
    final ItemEntity waiting =
        new ItemEntity(world, inside.x, inside.y, inside.z, new ItemStack(Items.HEART_OF_THE_SEA));
    waiting.setOwner(owner);
    world.spawnEntity(waiting);
    VaultRestoration.rearm(world, rolled.site());
    afterRestore(
        context,
        rolled,
        site -> {
          final List<ItemEntity> moved = atEntrance(world, site, Items.HEART_OF_THE_SEA);
          moved.forEach(ItemEntity::discard);
          context.assertTrue(moved.size() == 1, "The item should wait at the entrance");
          context.assertTrue(
              owner.equals(((ItemEntityAccessor) moved.getFirst()).heistCraft$pickupOwner()),
              "It should still wait for its owner");
          context.assertTrue(neverDespawns(moved), "The item should not despawn while it waits");
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = THROWER_BATCH, tickLimit = LIMIT)
  public void anItemAMobThrewWaitsAtTheEntranceForAnyone(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final Rolled rolled = armedForAMove(world, 100);
    final Vec3d inside = openFloor(world, rolled.site().sockets().getFirst().box());
    final AllayEntity alive = allay(world, inside);
    final AllayEntity gone = allay(world, inside);
    thrown(world, inside, Items.AMETHYST_SHARD, alive);
    thrown(world, inside, Items.PRISMARINE_SHARD, gone);
    gone.discard();
    VaultRestoration.rearm(world, rolled.site());
    afterRestore(
        context,
        rolled,
        site -> {
          alive.discard();
          final List<ItemEntity> fromAlive = atEntrance(world, site, Items.AMETHYST_SHARD);
          final List<ItemEntity> fromGone = atEntrance(world, site, Items.PRISMARINE_SHARD);
          fromAlive.forEach(ItemEntity::discard);
          fromGone.forEach(ItemEntity::discard);
          context.assertTrue(
              fromAlive.size() == 1 && fromGone.size() == 1,
              "Both items should wait at the entrance");
          context.assertTrue(
              ((ItemEntityAccessor) fromAlive.getFirst()).heistCraft$pickupOwner() == null,
              "A living mob is not an owner, so anyone may pick it up");
          context.assertTrue(
              ((ItemEntityAccessor) fromGone.getFirst()).heistCraft$pickupOwner() == null,
              "A mob that is gone is not an owner either");
          context.assertTrue(
              neverDespawns(fromAlive) && neverDespawns(fromGone),
              "The items should not despawn while they wait");
        });
  }

  private static AllayEntity allay(final ServerWorld world, final Vec3d at) {
    final AllayEntity allay = EntityType.ALLAY.create(world);
    allay.setAiDisabled(true);
    allay.setInvulnerable(true);
    allay.refreshPositionAndAngles(at.x, at.y, at.z, 0.0F, 0.0F);
    world.spawnEntity(allay);
    return allay;
  }

  private static void thrown(
      final ServerWorld world, final Vec3d at, final Item item, final AllayEntity thrower) {
    final ItemEntity entity = new ItemEntity(world, at.x, at.y, at.z, new ItemStack(item));
    entity.setThrower(thrower);
    world.spawnEntity(entity);
  }

  @GameTest(templateName = TEMPLATE, batchId = STASH_BATCH, tickLimit = LIMIT)
  public void itemsStashedInARebuiltRoomWaitAtTheEntrance(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final Rolled rolled = armedForAMove(world, 120);
    final BlockPos stash =
        BlockPos.ofFloored(openFloor(world, rolled.site().sockets().getFirst().box()));
    world.setBlockState(stash, Blocks.BARREL.getDefaultState());
    ((BarrelBlockEntity) world.getBlockEntity(stash)).setStack(0, new ItemStack(Items.ECHO_SHARD));
    VaultRestoration.rearm(world, rolled.site());
    afterRestore(
        context,
        rolled,
        site -> {
          final List<ItemEntity> moved = atEntrance(world, site, Items.ECHO_SHARD);
          moved.forEach(ItemEntity::discard);
          context.assertTrue(
              moved.size() == 1, "What was in the barrel should wait at the entrance");
          context.assertTrue(neverDespawns(moved), "It should not despawn while it waits");
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = DOOR_BATCH, tickLimit = LIMIT)
  public void aReArmBuildsTheVaultDoorLockedInTheNewRoom(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final Rolled rolled = armedForAMove(world, 160);
    final BlockBox before = rolled.site().sockets().get(vaultSocket(rolled.site().sockets())).box();
    final BlockBox after = rolled.expected().get(vaultSocket(rolled.expected())).box();
    final List<BlockPos> oldDoors = doorsIn(rolled.site(), before);
    context.assertFalse(oldDoors.isEmpty(), "The old vault room should have a door");
    context.assertTrue(
        oldDoors.stream().allMatch(door -> DoorLocks.store(world).get(door).isPresent()),
        "The old vault door should start locked");
    VaultRestoration.rearm(world, rolled.site());
    afterRestore(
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

  @GameTest(templateName = TEMPLATE, batchId = POST_BATCH, tickLimit = LIMIT)
  public void everyKeptPostInARebuiltRoomGetsItsGuard(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final Rolled rolled = armedForAMove(world, 180, expected -> keptPosts(world, expected) > 0);
    final int kept = keptPosts(world, rolled.expected());
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    player.getAbilities().creativeMode = false;
    world.getServer().getPlayerManager().remove(player);
    VaultRestoration.rearm(world, rolled.site());
    afterRestore(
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

  private static boolean neverDespawns(final List<ItemEntity> items) {
    return items.stream().allMatch(item -> item.getItemAge() == NEVER_DESPAWNS);
  }

  private static List<ItemEntity> atEntrance(
      final ServerWorld world, final VaultSite site, final Item item) {
    return world.getEntitiesByClass(
        ItemEntity.class,
        new Box(site.entrance()).expand(ENTRANCE_REACH),
        entity -> entity.getStack().isOf(item));
  }

  @GameTest(templateName = TEMPLATE, batchId = GONE_BATCH, tickLimit = LIMIT)
  public void aReArmWhoseRoomPoolsAreGoneKeepsItsRooms(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final Rolled rolled = armedForAMove(world, 200);
    final BlockBox vaultRoom =
        rolled.site().sockets().get(vaultSocket(rolled.site().sockets())).box();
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
    afterRestore(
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
                .get(Identifier.of(HeistCraft.MOD_ID, STRUCTURE));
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
            new ChunkPos(FAR, FAR));
    context.assertTrue(built.equals(authored), "The vault should keep its authored rooms");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = RETIRED_BATCH, tickLimit = LIMIT)
  public void aVaultRetiredBeforeItsReArmStaysRetired(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final Rolled rolled = armedForAMove(world, 220);
    VaultRestoration.rearm(world, rolled.site());
    VaultRetirement.abandon(world, rolled.site());
    afterRestore(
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

  @GameTest(templateName = TEMPLATE, batchId = OFF_BATCH, tickLimit = LIMIT)
  public void withRerollOffAReArmKeepsTheLayout(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final Rolled rolled = armedForAMove(world, 60);
    VaultRestoration.rearm(world, rolled.site());
    afterRestore(
        context,
        rolled,
        site ->
            context.assertTrue(
                site.sockets().equals(rolled.site().sockets()), "The layout should stay"));
  }

  @GameTest(templateName = TEMPLATE, batchId = LATE_BATCH, tickLimit = LIMIT)
  public void aRoomRebuiltBeforeItsItemsLoadWaitsToRescueThem(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final Rolled rolled = armedForAMove(world, 240);
    final ChunkPos chunk = new ChunkPos(rolled.site().sockets().getFirst().box().getCenter());
    final boolean entitiesLoaded = ChunkEntities.shown(world, chunk);
    InteriorRebuild.rebuildIn(world, rolled.site(), chunk);
    final Optional<Long> waiting = PendingRoomRescues.of(world).siteFor(chunk);
    rolled.rig().remove();
    context.assertFalse(entitiesLoaded, "A chunk built this tick should not have its items yet");
    context.assertTrue(
        waiting.equals(Optional.of(rolled.site().key())),
        "The rebuilt room should wait to rescue the items its chunk has not loaded");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = LATE_BATCH, tickLimit = LIMIT)
  public void anItemLoadingInAWaitingRoomMovesToTheEntrance(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final Rolled rolled = armedForAMove(world, 260);
    final BlockBox room = rolled.site().sockets().getFirst().box();
    final Vec3d inside = openFloor(world, room);
    final ItemEntity item =
        new ItemEntity(world, inside.x, inside.y, inside.z, new ItemStack(Items.NAUTILUS_SHELL));
    PendingRoomRescues.onLoad(item, world);
    final boolean stayedWhileNotWaiting = item.getPos().equals(inside);
    PendingRoomRescues.of(world).expect(item.getChunkPos(), rolled.site().key());
    PendingRoomRescues.onLoad(item, world);
    final double fromEntrance = item.getPos().distanceTo(Vec3d.ofCenter(rolled.site().entrance()));
    final boolean neverDespawns = item.getItemAge() == NEVER_DESPAWNS;
    rolled.rig().remove();
    context.assertTrue(
        stayedWhileNotWaiting, "An item in a room that is not waiting should stay where it is");
    context.assertTrue(fromEntrance < 1.0E-6, "The item should move to the entrance");
    context.assertTrue(neverDespawns, "The item should not despawn while it waits");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = LATE_BATCH, tickLimit = LIMIT)
  public void aWaitingRoomIsForgottenOnceItsItemsHaveLoaded(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final Rolled rolled = armedForAMove(world, 280);
    final ChunkPos loaded = new ChunkPos(context.getAbsolutePos(BlockPos.ORIGIN));
    final ChunkPos gone = new ChunkPos(rolled.site().entrance());
    final PendingRoomRescues pending = PendingRoomRescues.of(world);
    pending.expect(loaded, rolled.site().key());
    final boolean entitiesLoaded = ChunkEntities.shown(world, loaded);
    PendingRoomRescues.forgetLoaded(world);
    final boolean loadedForgotten = pending.siteFor(loaded).isEmpty();
    rolled.rig().remove();
    pending.expect(gone, rolled.site().key());
    PendingRoomRescues.forgetLoaded(world);
    context.assertTrue(entitiesLoaded, "The test's own chunk should have its items loaded");
    context.assertTrue(loadedForgotten, "A room whose items have loaded should stop waiting");
    context.assertTrue(
        pending.siteFor(gone).isEmpty(), "A room whose vault is gone should stop waiting");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = HIDDEN_BATCH, tickLimit = LIMIT)
  public void aWaitingRoomKeepsWaitingWhileItsItemsAreHidden(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final Rolled rolled = armedForAMove(world, 300);
    final ChunkPos here = new ChunkPos(context.getAbsolutePos(BlockPos.ORIGIN));
    final PendingRoomRescues pending = PendingRoomRescues.of(world);
    pending.expect(here, rolled.site().key());
    final boolean waitingWhileHidden =
        ChunkEntities.whileHidden(
            world,
            here,
            () -> {
              PendingRoomRescues.forgetLoaded(world);
              return pending.siteFor(here).isPresent();
            });
    rolled.rig().remove();
    PendingRoomRescues.forgetLoaded(world);
    context.assertTrue(
        waitingWhileHidden,
        "A room should keep waiting while its chunk is hiding its items to unload them");
    context.assertTrue(
        pending.siteFor(here).isEmpty(), "The room should stop waiting once its vault is gone");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = HIDDEN_BATCH, tickLimit = LIMIT)
  public void aRoomRebuiltWhileItsItemsAreHiddenWaitsToRescueThem(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final Rolled rolled = armedForAMove(world, 320);
    final ChunkPos room = new ChunkPos(rolled.site().sockets().getFirst().box().getCenter());
    TestWaits.when(
        context,
        LIMIT - 20,
        () -> {
          SiteChunks.request(world, room);
          return ChunkEntities.shown(world, room);
        },
        "The room's chunk should show its entities",
        () -> {
          final Optional<Long> waiting =
              ChunkEntities.whileHidden(
                  world,
                  room,
                  () -> {
                    InteriorRebuild.rebuildIn(world, rolled.site(), room);
                    return PendingRoomRescues.of(world).siteFor(room);
                  });
          rolled.rig().remove();
          PendingRoomRescues.forgetLoaded(world);
          context.assertTrue(
              waiting.equals(Optional.of(rolled.site().key())),
              "A room rebuilt while its chunk is hiding its items should wait to rescue them");
          context.complete();
        });
  }
}
