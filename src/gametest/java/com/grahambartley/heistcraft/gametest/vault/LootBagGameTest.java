package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.bag.BagBurden;
import com.grahambartley.heistcraft.vault.bag.HeavyLoot;
import com.grahambartley.heistcraft.vault.bag.LootBagEntity;
import com.grahambartley.heistcraft.vault.bag.LootBags;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.loot.DroppedItemOwners;
import com.grahambartley.heistcraft.vault.loot.StolenStamp;
import com.grahambartley.shared.menus.api.ItemStore;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class LootBagGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-loot-bag";
  private static final int LIMIT = 120;
  private static final int LANDS_WITHIN = 60;
  private static final int BAG_SLOT = 8;
  private static final BlockPos BOX = new BlockPos(6, 1, 7);
  private static final double FAR_OUTSIDE = 40.0;
  private static final BlockPos STAND = new BlockPos(5, 1, 7);
  private static final double CLOSE = 1.0e-6;
  private static final double HIGH_UP = 60.0;

  private static VaultTestRig rig(final TestContext context) {
    return VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
  }

  private static ConnectedTestPlayer survivor(final TestContext context, final BlockPos at) {
    return ConnectedTestPlayer.join(context).inSurvival().standingAt(context, at);
  }

  private static int held(final ItemStack bag, final Item item) {
    return ItemStore.contents(bag).stream()
        .filter(stack -> stack.isOf(item))
        .mapToInt(ItemStack::getCount)
        .sum();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void heavyLootLeavesABoxOnlyInABagWithRoom(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ConnectedTestPlayer joined = survivor(context, STAND);
    final ServerPlayerEntity player = joined.player();
    final var box = VaultLootSupport.place(context, BOX, DepositBoxKind.ORDINARY);
    box.hold(
        player.getUuid(), List.of(new ItemStack(Items.GOLD_BLOCK, 3), new ItemStack(Items.BREAD)));
    VaultLootSupport.use(context, player, BOX);
    VaultLootSupport.click(player, 0);
    context.assertTrue(
        VaultLootSupport.carried(player) == 0, "Gold blocks should not leave without a bag");
    context.assertTrue(
        joined.receivedMessageKeys().contains(HeavyLoot.NEEDS_BAG_KEY), "The player is told why");
    VaultLootSupport.click(player, 1);
    context.assertTrue(player.getInventory().count(Items.BREAD) == 1, "Light loot needs no bag");
    final ItemStack bag = new ItemStack(LootBags.item());
    player.getInventory().setStack(BAG_SLOT, bag);
    VaultLootSupport.click(player, 0);
    context.assertTrue(held(bag, Items.GOLD_BLOCK) == 2, "Two gold blocks weigh 72 of 100");
    context.assertTrue(
        box.share(player.getUuid()).orElseThrow().total() == 1, "The third stays in the box");
    context.assertTrue(
        player.getInventory().count(Items.GOLD_BLOCK) == 0, "No gold block is carried loose");
    VaultLootSupport.click(player, 0);
    context.assertTrue(
        joined.receivedMessageKeys().contains(HeavyLoot.BAG_FULL_KEY), "The bag is too full");
    player.closeHandledScreen();
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void droppedHeavyLootInAVaultIsPickedUpIntoABag(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final ServerPlayerEntity player = survivor(context, STAND).player();
    final ItemEntity drop = context.spawnItem(Items.GOLD_BLOCK, VaultTestRig.INSIDE);
    drop.setPickupDelay(0);
    drop.onPlayerCollision(player);
    context.assertTrue(
        drop.isAlive() && VaultLootSupport.carried(player) == 0,
        "Without a bag the gold block stays on the floor");
    final Vec3d inside = player.getPos();
    player.setPosition(inside.add(0, 0, -FAR_OUTSIDE));
    drop.onPlayerCollision(player);
    context.assertTrue(
        drop.isAlive() && VaultLootSupport.carried(player) == 0,
        "Reaching in from outside the vault changes nothing");
    player.setPosition(inside);
    final ItemStack bag = new ItemStack(LootBags.item());
    player.getInventory().setStack(BAG_SLOT, bag);
    drop.onPlayerCollision(player);
    context.assertTrue(held(bag, Items.GOLD_BLOCK) == 1, "With a bag it goes straight in");
    context.assertFalse(drop.isAlive(), "The drop is gone once picked up");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aLoadedBagSlowsItsCarrierAndAFullOneStopsSprinting(final TestContext context) {
    final ServerPlayerEntity player = survivor(context, STAND).player();
    final double walking = player.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED);
    carry(player, VaultLootSupport.bagOf(new ItemStack(Items.GOLD_INGOT, 12)));
    assertSpeed(context, player, walking);
    carry(player, VaultLootSupport.bagOf(new ItemStack(Items.GOLD_INGOT, 13)));
    assertSpeed(context, player, walking * 0.90);
    context.assertFalse(BagBurden.stopsSprinting(player), "Over 50 still sprints");
    player.setSprinting(true);
    carry(player, VaultLootSupport.bagOf(new ItemStack(Items.GOLD_INGOT, 21)));
    context.assertFalse(player.isSprinting(), "Over 80 stops a sprint");
    assertSpeed(context, player, walking * 0.75);
    player.setSprinting(true);
    context.assertFalse(player.isSprinting(), "Over 80 starts no sprint");
    carry(player, ItemStack.EMPTY);
    assertSpeed(context, player, walking);
    ConnectedTestPlayer.finish(context, player);
  }

  private static void carry(final ServerPlayerEntity player, final ItemStack bag) {
    player.getInventory().setStack(BAG_SLOT, bag);
    BagBurden.weigh(player);
  }

  private static void assertSpeed(
      final TestContext context, final ServerPlayerEntity player, final double wanted) {
    final double speed = player.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED);
    context.assertTrue(
        Math.abs(speed - wanted) < CLOSE, "Speed should be " + wanted + ", not " + speed);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aThrownBagLandsWithinEightBlocksWithEverythingInIt(final TestContext context) {
    final ServerPlayerEntity thrower = survivor(context, new BlockPos(1, 1, 2)).player();
    final ItemStack bag =
        VaultLootSupport.bagOf(new ItemStack(Items.GOLD_BLOCK, 2), new ItemStack(Items.BREAD, 5));
    final LootBagEntity thrown = thrownBy(context, thrower, bag);
    final Vec3d from = thrown.getPos();
    TestWaits.when(
        context,
        LANDS_WITHIN,
        thrown::stuck,
        "The bag should come to rest",
        () -> {
          context.assertTrue(
              thrown.getPos().subtract(from).horizontalLength() <= LootBagEntity.RANGE,
              "A bag flies 8 blocks at most");
          TestWaits.when(
              context,
              LANDS_WITHIN,
              () -> {
                thrown.onPlayerCollision(thrower);
                return !thrown.isAlive();
              },
              "The bag should be picked back up",
              () -> {
                final ItemStack back = LootBags.carriedBy(thrower).findFirst().orElseThrow();
                context.assertTrue(
                    held(back, Items.GOLD_BLOCK) == 2 && held(back, Items.BREAD) == 5,
                    "Nothing should be lost in the throw");
                ConnectedTestPlayer.finish(context, thrower);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aThrowInOpenAirGoesNoFurtherThanEightBlocks(final TestContext context) {
    final ServerPlayerEntity thrower = survivor(context, STAND).player();
    final ServerWorld world = context.getWorld();
    for (final float pitch : List.of(0.0f, -20.0f, -45.0f, -70.0f)) {
      final LootBagEntity bag =
          LootBagEntity.thrown(world, thrower, new ItemStack(LootBags.item()));
      final NbtCompound high = bag.writeNbt(new NbtCompound());
      final Vec3d start = bag.getPos().add(0.0, HIGH_UP, 0.0);
      high.putDouble("from_y", start.y);
      bag.readNbt(high);
      bag.setPosition(start);
      bag.setVelocity(Vec3d.fromPolar(pitch, 0.0f).multiply(LootBagEntity.RANGE / 10.0));
      double furthest = 0.0;
      while (bag.getY() > start.y - HIGH_UP / 2) {
        bag.tick();
        furthest = Math.max(furthest, bag.getPos().subtract(start).horizontalLength());
      }
      context.assertTrue(
          furthest <= LootBagEntity.RANGE + CLOSE, "Thrown at " + pitch + " it went " + furthest);
      context.assertTrue(furthest > 1.0, "Thrown at " + pitch + " it should leave the thrower");
    }
    ConnectedTestPlayer.finish(context, thrower);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aBagWhoseFloorGoesDropsAsItsThrowersItem(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final ServerPlayerEntity thrower = survivor(context, new BlockPos(1, 1, 2)).player();
    final LootBagEntity thrown =
        thrownBy(context, thrower, VaultLootSupport.bagOf(new ItemStack(Items.GOLD_BLOCK, 2)));
    TestWaits.when(
        context,
        LANDS_WITHIN,
        thrown::stuck,
        "The bag should come to rest",
        () -> {
          world.removeBlock(thrown.stuckBlock().orElseThrow(), false);
          TestWaits.when(
              context,
              LANDS_WITHIN,
              () -> !thrown.isAlive(),
              "The bag should drop with its floor gone",
              () -> {
                final List<ItemEntity> dropped =
                    world.getEntitiesByClass(
                        ItemEntity.class,
                        context.getTestBox().expand(1.0),
                        item -> LootBags.isBag(item.getStack()));
                context.assertTrue(
                    dropped.size() == 1
                        && held(dropped.getFirst().getStack(), Items.GOLD_BLOCK) == 2,
                    "One bag should drop with its gold");
                context.assertTrue(
                    DroppedItemOwners.of(world, dropped.getFirst())
                        .equals(Optional.of(thrower.getUuid())),
                    "It should still be the thrower's");
                ConnectedTestPlayer.finish(context, thrower);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCrewmateCatchesAThrownBagInTheAir(final TestContext context) {
    final ServerPlayerEntity thrower = survivor(context, new BlockPos(4, 1, 1)).player();
    final ServerPlayerEntity catcher = survivor(context, new BlockPos(4, 1, 3)).player();
    final LootBagEntity thrown =
        thrownBy(context, thrower, VaultLootSupport.bagOf(new ItemStack(Items.GOLD_BLOCK, 2)));
    thrown.onPlayerCollision(thrower);
    context.assertTrue(thrown.isAlive(), "The bag leaves the thrower's hands");
    thrown.onPlayerCollision(catcher);
    context.assertFalse(thrown.isAlive(), "A crewmate takes the bag out of the air");
    context.assertTrue(
        held(LootBags.carriedBy(catcher).findFirst().orElseThrow(), Items.GOLD_BLOCK) == 2,
        "The bag arrives with its loot");
    ConnectedTestPlayer.leaveWithoutFinishing(context, thrower);
    ConnectedTestPlayer.finish(context, catcher);
  }

  private static LootBagEntity thrownBy(
      final TestContext context, final ServerPlayerEntity thrower, final ItemStack bag) {
    thrower.setStackInHand(Hand.MAIN_HAND, bag);
    bag.use(context.getWorld(), thrower, Hand.MAIN_HAND);
    context.assertTrue(thrower.getMainHandStack().isEmpty(), "The bag should leave the hand");
    return context
        .getWorld()
        .getEntitiesByClass(LootBagEntity.class, context.getTestBox().expand(1.0), Entity::isAlive)
        .getFirst();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void stolenEmeraldsInABagStillCountAsStolen(final TestContext context) {
    final ServerPlayerEntity player = survivor(context, STAND).player();
    final ItemStack emeralds = new ItemStack(Items.EMERALD, 7);
    StolenStamp.stamp(emeralds);
    player.getInventory().setStack(BAG_SLOT, VaultLootSupport.bagOf(emeralds));
    context.assertTrue(StolenStamp.carriedBy(player) == 7, "A bag does not hide stolen emeralds");
    ConnectedTestPlayer.finish(context, player);
  }
}
