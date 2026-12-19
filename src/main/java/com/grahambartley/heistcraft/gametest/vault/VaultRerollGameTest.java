package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.mixin.ItemEntityAccessor;
import com.grahambartley.heistcraft.vault.enemy.TurnkeyEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.failsafe.VaultRestoration;
import com.grahambartley.heistcraft.vault.failsafe.VaultRestores;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlock;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import com.grahambartley.heistcraft.vault.site.VaultSocket;
import com.grahambartley.heistcraft.vault.world.InteriorRebuild;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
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
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.AfterBatch;
import net.minecraft.test.BeforeBatch;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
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
  private static final String GUARD_BATCH = "vault-reroll-guard";
  private static final String STRUCTURE = "waystation_plains";
  private static final String START_POOL = "vault/waystation/plains/cabin";
  private static final int FAR = 1_700_000;
  private static final int LIMIT = 400;
  private static final int WAITED = 60;
  private static final int MOST_RUNS = 64;
  private static final int ENTRANCE_REACH = 3;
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
    final VaultStructureRig rig =
        VaultStructureRig.build(
            world, STRUCTURE, START_POOL, new ChunkPos(FAR + offset, FAR), 150, 1L);
    final VaultSite built = rig.adoptAll();
    final int place = vaultSocket(built.sockets());
    VaultSite site = built;
    for (int run = 1; run <= MOST_RUNS; run++) {
      site = site.rearmed();
      final List<VaultSocket> expected = InteriorRebuild.rolledSockets(world, site);
      if (vaultSocket(expected) != place) {
        VaultSites.of(world).put(site);
        return new Rolled(rig, site, expected);
      }
    }
    throw new IllegalStateException("No run in " + MOST_RUNS + " moved the vault room");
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
    final ServerWorld world = context.getWorld();
    TestWaits.when(
        context,
        LIMIT - 40,
        () -> !VaultRestores.of(world).isRunning(rolled.site().key()),
        "The re-arm walk should finish",
        () -> {
          final VaultSite site = rolled.rig().site();
          rolled.rig().remove();
          check.accept(site);
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = MOVE_BATCH, tickLimit = LIMIT)
  public void aReArmMovesTheVaultRoomAndItsWard(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final Rolled rolled = armedForAMove(world, 0);
    final VaultSocket before = rolled.site().sockets().get(vaultSocket(rolled.site().sockets()));
    final VaultSocket after = rolled.expected().get(vaultSocket(rolled.expected()));
    VaultRestoration.afterRearm(world, rolled.site());
    afterRestore(
        context,
        rolled,
        site -> {
          context.assertTrue(
              topBoxIn(world, after.box()), "The vault room should stand in its new place");
          context.assertFalse(topBoxIn(world, before.box()), "The old vault room should be gone");
          context.assertTrue(
              site.warded(after.box().getCenter()), "The ward should follow the vault room");
          context.assertFalse(
              site.warded(before.box().getCenter()), "The old room should lose its ward");
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = WAIT_BATCH, tickLimit = LIMIT)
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
    VaultRestoration.afterRearm(world, rolled.site());
    TestWaits.when(
        context,
        LIMIT / 2,
        () -> onlyRebuildsLeft(world, rolled.site().key()),
        "The rest of the restore should go on while a player is nearby",
        () ->
            context.waitAndRun(
                WAITED,
                () -> {
                  final VaultSite waiting = rolled.rig().site();
                  context.assertTrue(
                      VaultRestores.of(world).isRunning(waiting.key()), "The walk should wait");
                  context.assertTrue(
                      waiting.sockets().equals(rolled.site().sockets()),
                      "Nothing should roll while a player is nearby");
                  world.getServer().getPlayerManager().remove(player);
                  afterRestore(
                      context,
                      rolled,
                      site -> {
                        context.assertTrue(
                            topBoxIn(world, after.box()),
                            "The vault room should move once nobody is nearby");
                        context.assertFalse(
                            topBoxIn(world, before.box()), "The old vault room should be gone");
                      });
                }));
  }

  private static boolean onlyRebuildsLeft(final ServerWorld world, final long site) {
    return VaultRestores.of(world).jobs().stream()
        .anyMatch(job -> job.site() == site && job.rebuildsNext());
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
    dropped.setNeverDespawn();
    world.spawnEntity(dropped);
    VaultRestoration.afterRearm(world, rolled.site());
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
    waiting.setNeverDespawn();
    world.spawnEntity(waiting);
    VaultRestoration.afterRearm(world, rolled.site());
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
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = THROWER_BATCH, tickLimit = LIMIT)
  public void anItemAMobThrewWaitsAtTheEntranceForAnyone(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final Rolled rolled = armedForAMove(world, 100);
    final Vec3d inside = openFloor(world, rolled.site().sockets().getFirst().box());
    final AllayEntity allay = EntityType.ALLAY.create(world);
    allay.setAiDisabled(true);
    allay.refreshPositionAndAngles(inside.x, inside.y, inside.z, 0.0F, 0.0F);
    world.spawnEntity(allay);
    final ItemEntity thrown =
        new ItemEntity(world, inside.x, inside.y, inside.z, new ItemStack(Items.AMETHYST_SHARD));
    thrown.setThrower(allay);
    thrown.setNeverDespawn();
    world.spawnEntity(thrown);
    allay.discard();
    VaultRestoration.afterRearm(world, rolled.site());
    afterRestore(
        context,
        rolled,
        site -> {
          final List<ItemEntity> moved = atEntrance(world, site, Items.AMETHYST_SHARD);
          moved.forEach(ItemEntity::discard);
          context.assertTrue(moved.size() == 1, "The item should wait at the entrance");
          context.assertTrue(
              ((ItemEntityAccessor) moved.getFirst()).heistCraft$pickupOwner() == null,
              "A mob is not an owner, so anyone may pick it up");
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = STASH_BATCH, tickLimit = LIMIT)
  public void itemsStashedInARebuiltRoomWaitAtTheEntrance(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final Rolled rolled = armedForAMove(world, 120);
    final BlockPos stash =
        BlockPos.ofFloored(openFloor(world, rolled.site().sockets().getFirst().box()));
    world.setBlockState(stash, Blocks.BARREL.getDefaultState());
    ((BarrelBlockEntity) world.getBlockEntity(stash)).setStack(0, new ItemStack(Items.ECHO_SHARD));
    VaultRestoration.afterRearm(world, rolled.site());
    afterRestore(
        context,
        rolled,
        site -> {
          final List<ItemEntity> moved = atEntrance(world, site, Items.ECHO_SHARD);
          moved.forEach(ItemEntity::discard);
          context.assertTrue(
              moved.size() == 1, "What was in the barrel should wait at the entrance");
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = GUARD_BATCH, tickLimit = LIMIT)
  public void guardsLeaveARebuiltRoom(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final Rolled rolled = armedForAMove(world, 140);
    final Vec3d inside = openFloor(world, rolled.site().sockets().getFirst().box());
    final BlockPos outsidePost = rolled.site().entrance();
    final TurnkeyEntity postedInside =
        guard(world, rolled.site(), inside, BlockPos.ofFloored(inside));
    final TurnkeyEntity postedOutside = guard(world, rolled.site(), inside, outsidePost);
    VaultRestoration.afterRearm(world, rolled.site());
    afterRestore(
        context,
        rolled,
        site -> {
          final boolean returned = postedOutside.getBlockPos().equals(outsidePost);
          postedOutside.discard();
          context.assertTrue(
              postedInside.isRemoved(), "A guard posted in the old room should be dismissed");
          context.assertTrue(returned, "A guard posted elsewhere should go back to its post");
        });
  }

  private static TurnkeyEntity guard(
      final ServerWorld world, final VaultSite site, final Vec3d at, final BlockPos post) {
    final TurnkeyEntity guard = VaultEnemies.TURNKEY.create(world);
    guard.setAiDisabled(true);
    guard.refreshPositionAndAngles(at.x, at.y, at.z, 0.0F, 0.0F);
    guard.stationAt(site, post);
    world.spawnEntity(guard);
    return guard;
  }

  private static List<ItemEntity> atEntrance(
      final ServerWorld world, final VaultSite site, final Item item) {
    return world.getEntitiesByClass(
        ItemEntity.class,
        new Box(site.entrance()).expand(ENTRANCE_REACH),
        entity -> entity.getStack().isOf(item));
  }

  @GameTest(templateName = TEMPLATE, batchId = OFF_BATCH, tickLimit = LIMIT)
  public void withRerollOffAReArmKeepsTheLayout(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final Rolled rolled = armedForAMove(world, 60);
    VaultRestoration.afterRearm(world, rolled.site());
    afterRestore(
        context,
        rolled,
        site ->
            context.assertTrue(
                site.sockets().equals(rolled.site().sockets()), "The layout should stay"));
  }
}
