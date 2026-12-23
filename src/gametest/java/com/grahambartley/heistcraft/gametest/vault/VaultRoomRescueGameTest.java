package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.mixin.ItemEntityAccessor;
import com.grahambartley.heistcraft.vault.bag.LootBagEntity;
import com.grahambartley.heistcraft.vault.bag.LootBags;
import com.grahambartley.heistcraft.vault.failsafe.VaultRestoration;
import com.grahambartley.heistcraft.vault.site.SiteChunks;
import com.grahambartley.heistcraft.vault.world.InteriorRebuild;
import com.grahambartley.heistcraft.vault.world.PendingRoomRescues;
import com.grahambartley.shared.chunks.ChunkEntities;
import com.grahambartley.shared.menus.api.ItemStore;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.BundleContentsComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.AllayEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;

public final class VaultRoomRescueGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String DROP_BATCH = "vault-room-rescue-drop";
  private static final String OWNER_BATCH = "vault-room-rescue-owner";
  private static final String THROWER_BATCH = "vault-room-rescue-thrower";
  private static final String STASH_BATCH = "vault-room-rescue-stash";
  private static final String LATE_BATCH = "vault-room-rescue-late";
  private static final String BAG_BATCH = "vault-room-rescue-bag";
  private static final String HIDDEN_BATCH = "vault-room-rescue-hidden";

  @GameTest(templateName = TEMPLATE, batchId = DROP_BATCH, tickLimit = RerolledVault.LIMIT)
  public void droppedItemsInARebuiltRoomMoveToTheEntrance(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final RerolledVault rolled = RerolledVault.armedForAMove(world, 40);
    final ServerPlayerEntity owner = context.createMockCreativeServerPlayerInWorld();
    final BlockBox room = rolled.site().sockets().getFirst().box();
    final Vec3d inside = RerolledVault.openFloor(world, room);
    final ItemEntity dropped =
        new ItemEntity(world, inside.x, inside.y, inside.z, new ItemStack(Items.NAUTILUS_SHELL));
    dropped.setThrower(owner);
    world.spawnEntity(dropped);
    VaultRestoration.rearm(world, rolled.site());
    RerolledVault.afterRestore(
        context,
        rolled,
        site -> {
          final List<ItemEntity> left =
              world.getEntitiesByClass(
                  ItemEntity.class,
                  Box.from(room),
                  item -> item.getStack().isOf(Items.NAUTILUS_SHELL));
          final List<ItemEntity> moved =
              RerolledVault.atEntrance(world, site, Items.NAUTILUS_SHELL);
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
          context.assertTrue(
              RerolledVault.neverDespawns(moved), "The item should not despawn while it waits");
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BAG_BATCH, tickLimit = RerolledVault.LIMIT)
  public void aLootBagLyingInARebuiltRoomWaitsForItsThrower(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final RerolledVault rolled = RerolledVault.armedForAMove(world, 340);
    final ServerPlayerEntity thrower = ConnectedTestPlayer.join(context).inSurvival().player();
    final BlockBox room = rolled.site().sockets().getFirst().box();
    final LootBagEntity bag =
        LootBagEntity.thrown(world, thrower, bagOf(new ItemStack(Items.GOLD_BLOCK, 2)));
    bag.setPosition(RerolledVault.openFloor(world, room));
    world.spawnEntity(bag);
    VaultRestoration.rearm(world, rolled.site());
    RerolledVault.afterRestore(
        context,
        rolled,
        site -> {
          final List<ItemEntity> moved = RerolledVault.atEntrance(world, site, LootBags.item());
          moved.forEach(ItemEntity::discard);
          ConnectedTestPlayer.leaveWithoutFinishing(context, thrower);
          context.assertFalse(bag.isAlive(), "The bag should leave the rebuilt room");
          context.assertTrue(moved.size() == 1, "One bag should wait at the entrance");
          context.assertTrue(
              ItemStore.contents(moved.getFirst().getStack()).stream()
                      .mapToInt(ItemStack::getCount)
                      .sum()
                  == 2,
              "It should keep its gold");
          context.assertTrue(
              thrower
                  .getUuid()
                  .equals(((ItemEntityAccessor) moved.getFirst()).heistCraft$pickupOwner()),
              "It should wait for the player who threw it");
          context.assertTrue(
              RerolledVault.neverDespawns(moved), "It should not despawn while it waits");
        });
  }

  private static ItemStack bagOf(final ItemStack loot) {
    final ItemStack bag = new ItemStack(LootBags.item());
    bag.set(DataComponentTypes.BUNDLE_CONTENTS, new BundleContentsComponent(List.of(loot)));
    return bag;
  }

  @GameTest(templateName = TEMPLATE, batchId = LATE_BATCH, tickLimit = RerolledVault.LIMIT)
  public void aLootBagLoadingInAWaitingRoomMovesToTheEntrance(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final RerolledVault rolled = RerolledVault.armedForAMove(world, 360);
    final BlockBox room = rolled.site().sockets().getFirst().box();
    final LootBagEntity bag = new LootBagEntity(LootBags.entity(), world);
    bag.setItem(bagOf(new ItemStack(Items.GOLD_BLOCK, 2)));
    bag.setPosition(RerolledVault.openFloor(world, room));
    PendingRoomRescues.onLoad(bag, world);
    final boolean stayedWhileNotWaiting = !bag.isRemoved();
    PendingRoomRescues.of(world).expect(bag.getChunkPos(), rolled.site().key());
    PendingRoomRescues.onLoad(bag, world);
    final List<ItemEntity> moved = RerolledVault.atEntrance(world, rolled.site(), LootBags.item());
    moved.forEach(ItemEntity::discard);
    rolled.rig().remove();
    context.assertTrue(stayedWhileNotWaiting, "A bag in a room that is not waiting should stay");
    context.assertTrue(bag.isRemoved(), "The bag should leave the waiting room");
    context.assertTrue(moved.size() == 1, "It should move to the entrance");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = OWNER_BATCH, tickLimit = RerolledVault.LIMIT)
  public void anItemWaitingForItsOwnerKeepsItsOwner(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final RerolledVault rolled = RerolledVault.armedForAMove(world, 80);
    final UUID owner = UUID.randomUUID();
    final Vec3d inside = RerolledVault.openFloor(world, rolled.site().sockets().getFirst().box());
    final ItemEntity waiting =
        new ItemEntity(world, inside.x, inside.y, inside.z, new ItemStack(Items.HEART_OF_THE_SEA));
    waiting.setOwner(owner);
    world.spawnEntity(waiting);
    VaultRestoration.rearm(world, rolled.site());
    RerolledVault.afterRestore(
        context,
        rolled,
        site -> {
          final List<ItemEntity> moved =
              RerolledVault.atEntrance(world, site, Items.HEART_OF_THE_SEA);
          moved.forEach(ItemEntity::discard);
          context.assertTrue(moved.size() == 1, "The item should wait at the entrance");
          context.assertTrue(
              owner.equals(((ItemEntityAccessor) moved.getFirst()).heistCraft$pickupOwner()),
              "It should still wait for its owner");
          context.assertTrue(
              RerolledVault.neverDespawns(moved), "The item should not despawn while it waits");
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = THROWER_BATCH, tickLimit = RerolledVault.LIMIT)
  public void anItemAMobThrewWaitsAtTheEntranceForAnyone(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final RerolledVault rolled = RerolledVault.armedForAMove(world, 100);
    final Vec3d inside = RerolledVault.openFloor(world, rolled.site().sockets().getFirst().box());
    final AllayEntity alive = allay(world, inside);
    final AllayEntity gone = allay(world, inside);
    thrown(world, inside, Items.AMETHYST_SHARD, alive);
    thrown(world, inside, Items.PRISMARINE_SHARD, gone);
    gone.discard();
    VaultRestoration.rearm(world, rolled.site());
    RerolledVault.afterRestore(
        context,
        rolled,
        site -> {
          alive.discard();
          final List<ItemEntity> fromAlive =
              RerolledVault.atEntrance(world, site, Items.AMETHYST_SHARD);
          final List<ItemEntity> fromGone =
              RerolledVault.atEntrance(world, site, Items.PRISMARINE_SHARD);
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
              RerolledVault.neverDespawns(fromAlive) && RerolledVault.neverDespawns(fromGone),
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

  @GameTest(templateName = TEMPLATE, batchId = STASH_BATCH, tickLimit = RerolledVault.LIMIT)
  public void itemsStashedInARebuiltRoomWaitAtTheEntrance(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final RerolledVault rolled = RerolledVault.armedForAMove(world, 120);
    final BlockPos stash =
        BlockPos.ofFloored(
            RerolledVault.openFloor(world, rolled.site().sockets().getFirst().box()));
    world.setBlockState(stash, Blocks.BARREL.getDefaultState());
    ((BarrelBlockEntity) world.getBlockEntity(stash)).setStack(0, new ItemStack(Items.ECHO_SHARD));
    VaultRestoration.rearm(world, rolled.site());
    RerolledVault.afterRestore(
        context,
        rolled,
        site -> {
          final List<ItemEntity> moved = RerolledVault.atEntrance(world, site, Items.ECHO_SHARD);
          moved.forEach(ItemEntity::discard);
          context.assertTrue(
              moved.size() == 1, "What was in the barrel should wait at the entrance");
          context.assertTrue(
              RerolledVault.neverDespawns(moved), "It should not despawn while it waits");
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = LATE_BATCH, tickLimit = RerolledVault.LIMIT)
  public void aRoomRebuiltBeforeItsItemsLoadWaitsToRescueThem(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final RerolledVault rolled = RerolledVault.armedForAMove(world, 240);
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

  @GameTest(templateName = TEMPLATE, batchId = LATE_BATCH, tickLimit = RerolledVault.LIMIT)
  public void anItemLoadingInAWaitingRoomMovesToTheEntrance(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final RerolledVault rolled = RerolledVault.armedForAMove(world, 260);
    final BlockBox room = rolled.site().sockets().getFirst().box();
    final Vec3d inside = RerolledVault.openFloor(world, room);
    final ItemEntity item =
        new ItemEntity(world, inside.x, inside.y, inside.z, new ItemStack(Items.NAUTILUS_SHELL));
    PendingRoomRescues.onLoad(item, world);
    final boolean stayedWhileNotWaiting = item.getPos().equals(inside);
    PendingRoomRescues.of(world).expect(item.getChunkPos(), rolled.site().key());
    PendingRoomRescues.onLoad(item, world);
    final double fromEntrance = item.getPos().distanceTo(Vec3d.ofCenter(rolled.site().entrance()));
    final boolean neverDespawns = item.getItemAge() == RerolledVault.NEVER_DESPAWNS;
    rolled.rig().remove();
    context.assertTrue(
        stayedWhileNotWaiting, "An item in a room that is not waiting should stay where it is");
    context.assertTrue(fromEntrance < 1.0E-6, "The item should move to the entrance");
    context.assertTrue(neverDespawns, "The item should not despawn while it waits");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = LATE_BATCH, tickLimit = RerolledVault.LIMIT)
  public void aWaitingRoomIsForgottenOnceItsItemsHaveLoaded(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final RerolledVault rolled = RerolledVault.armedForAMove(world, 280);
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

  @GameTest(templateName = TEMPLATE, batchId = HIDDEN_BATCH, tickLimit = RerolledVault.LIMIT)
  public void aWaitingRoomKeepsWaitingWhileItsItemsAreHidden(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final RerolledVault rolled = RerolledVault.armedForAMove(world, 300);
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

  @GameTest(templateName = TEMPLATE, batchId = HIDDEN_BATCH, tickLimit = RerolledVault.LIMIT)
  public void aRoomRebuiltWhileItsItemsAreHiddenWaitsToRescueThem(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final RerolledVault rolled = RerolledVault.armedForAMove(world, 320);
    final ChunkPos room = new ChunkPos(rolled.site().sockets().getFirst().box().getCenter());
    TestWaits.when(
        context,
        RerolledVault.LIMIT - 20,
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
