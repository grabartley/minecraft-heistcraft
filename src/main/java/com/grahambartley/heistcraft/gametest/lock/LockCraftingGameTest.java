package com.grahambartley.heistcraft.gametest.lock;

import com.grahambartley.heistcraft.lock.KeyItem;
import com.grahambartley.heistcraft.lock.LockIdentity;
import com.grahambartley.heistcraft.lock.LockItem;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.SmithingRecipe;
import net.minecraft.recipe.input.SmithingRecipeInput;
import net.minecraft.screen.CraftingScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class LockCraftingGameTest implements FabricGameTest {

  private static final String BATCH = "lock-crafting";
  private static final int TICK_LIMIT = 20;
  private static final int SYNC_ID = 1;
  private static final double DROP_REACH = 2.0;
  private static final int RESULT_SLOT = 0;
  private static final int LEFT_BUTTON = 0;
  private static final int SEVERAL_LOCKS = 3;
  private static final int[] LOCK_PATTERN_SLOTS = {2, 4, 6, 7, 8, 9};

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void craftingALockHandsThePlayerOneMatchingKey(TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    player.getInventory().clear();
    final ItemStack lock = new ItemStack(LockItems.lock(LockMetal.IRON));

    lock.getItem().onCraftByPlayer(lock, context.getWorld(), player);

    final UUID id =
        LockIdentity.of(lock)
            .orElseThrow(() -> new AssertionError("A crafted lock should be keyed"));
    context.assertEquals(
        LockTestSupport.keysMatching(player, id),
        1,
        "Crafting a lock should hand over exactly one matching key");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theKeyHandedOverIsCutInTheLocksOwnMetal(TestContext context) {
    for (final LockMetal metal : LockMetal.softestFirst()) {
      final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
      player.getInventory().clear();
      final ItemStack lock = new ItemStack(LockItems.lock(metal));

      lock.getItem().onCraftByPlayer(lock, context.getWorld(), player);

      context.assertTrue(
          player.getInventory().contains(stack -> stack.getItem() == LockItems.key(metal)),
          "A " + metal.metal() + " lock should come with a " + metal.metal() + " key");
    }
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void twoLocksOffTheBenchAreNeverTheSameLock(TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    final ItemStack first = new ItemStack(LockItems.lock(LockMetal.GOLD));
    final ItemStack second = new ItemStack(LockItems.lock(LockMetal.GOLD));

    first.getItem().onCraftByPlayer(first, context.getWorld(), player);
    second.getItem().onCraftByPlayer(second, context.getWorld(), player);

    context.assertFalse(
        LockIdentity.of(first).equals(LockIdentity.of(second)),
        "Two crafted locks should never share an id");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aLockOutOfAnAutomatedCrafterIsStillKeyed(TestContext context) {
    final ItemStack lock = new ItemStack(LockItems.lock(LockMetal.COPPER));

    lock.getItem().onCraft(lock, context.getWorld());

    context.assertTrue(
        LockIdentity.of(lock).isPresent(),
        "A lock crafted without a player should still carry an id of its own");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aKeyedLockIsNotRekeyedWhenItPassesThroughTheBenchAgain(TestContext context) {
    final ItemStack lock = LockTestSupport.lock(LockMetal.DIAMOND, LockTestSupport.FIRST);

    lock.getItem().onCraft(lock, context.getWorld());

    context.assertTrue(
        LockIdentity.matches(lock, LockTestSupport.FIRST),
        "A keyed lock should keep its id, so its existing keys keep working");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void upgradingAnIronLockToNetheriteKeepsItsIdAndCutsNoSecondKey(TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    player.getInventory().clear();
    final SmithingRecipeInput bench =
        new SmithingRecipeInput(
            new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
            LockTestSupport.lock(LockMetal.IRON, LockTestSupport.FIRST),
            new ItemStack(Items.NETHERITE_INGOT));
    final SmithingRecipe recipe =
        context
            .getWorld()
            .getRecipeManager()
            .getFirstMatch(RecipeType.SMITHING, bench, context.getWorld())
            .orElseThrow(() -> new AssertionError("An iron lock should upgrade to a netherite one"))
            .value();

    final ItemStack upgraded = recipe.craft(bench, context.getWorld().getRegistryManager());
    upgraded.getItem().onCraftByPlayer(upgraded, context.getWorld(), player);

    context.assertTrue(
        upgraded.getItem() == LockItems.lock(LockMetal.NETHERITE),
        "The upgrade should yield a netherite lock");
    context.assertTrue(
        LockIdentity.matches(upgraded, LockTestSupport.FIRST),
        "An upgraded lock should keep its id, so its existing keys keep working");
    context.assertFalse(
        player.getInventory().contains(stack -> stack.getItem() instanceof KeyItem),
        "An upgraded lock should not cut a second key for a lock that already has one");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void shiftClickingALockOutOfTheBenchGivesOneLockAndOneMatchingKey(TestContext context) {
    final ServerPlayerEntity player = emptyHandedPlayer(context);
    final CraftingScreenHandler bench = benchSetForLocks(context, player, 1);

    bench.onSlotClick(RESULT_SLOT, LEFT_BUTTON, SlotActionType.QUICK_MOVE, player);

    assertOneMatchingKeyPerLock(context, player, bench, 1);
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void shiftClickingCraftsEveryLockWithAKeyOfItsOwn(TestContext context) {
    final ServerPlayerEntity player = emptyHandedPlayer(context);
    final CraftingScreenHandler bench = benchSetForLocks(context, player, SEVERAL_LOCKS);

    bench.onSlotClick(RESULT_SLOT, LEFT_BUTTON, SlotActionType.QUICK_MOVE, player);

    assertOneMatchingKeyPerLock(context, player, bench, SEVERAL_LOCKS);
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void clickingALockOutOfTheBenchGivesOneLockAndOneMatchingKey(TestContext context) {
    final ServerPlayerEntity player = emptyHandedPlayer(context);
    final CraftingScreenHandler bench = benchSetForLocks(context, player, 1);

    bench.onSlotClick(RESULT_SLOT, LEFT_BUTTON, SlotActionType.PICKUP, player);

    assertOneMatchingKeyPerLock(context, player, bench, 1);
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void shiftClickingALockWithNoRoomLeavesItOnTheBenchAndCutsNoKey(TestContext context) {
    final ServerPlayerEntity player = emptyHandedPlayer(context);
    Collections.fill(
        player.getInventory().main, new ItemStack(Items.DIRT, Items.DIRT.getMaxCount()));
    final CraftingScreenHandler bench = benchSetForLocks(context, player, 1);

    bench.onSlotClick(RESULT_SLOT, LEFT_BUTTON, SlotActionType.QUICK_MOVE, player);

    context.assertTrue(
        LockIdentity.of(bench.getSlot(RESULT_SLOT).getStack()).isEmpty(),
        "A lock that stays on the bench should not have been crafted yet");
    context.assertTrue(
        context
            .getWorld()
            .getEntitiesByClass(
                ItemEntity.class,
                player.getBoundingBox().expand(DROP_REACH),
                dropped -> dropped.getStack().getItem() instanceof KeyItem)
            .isEmpty(),
        "A lock that stays on the bench should cut no key");
    context.complete();
  }

  private static ServerPlayerEntity emptyHandedPlayer(final TestContext context) {
    final ServerPlayerEntity player = context.createMockCreativeServerPlayerInWorld();
    player.getInventory().clear();
    player.refreshPositionAfterTeleport(
        Vec3d.ofBottomCenter(context.getAbsolutePos(BlockPos.ORIGIN)));
    return player;
  }

  private static CraftingScreenHandler benchSetForLocks(
      final TestContext context, final ServerPlayerEntity player, final int locks) {
    final CraftingScreenHandler bench =
        new CraftingScreenHandler(
            SYNC_ID,
            player.getInventory(),
            ScreenHandlerContext.create(
                context.getWorld(), context.getAbsolutePos(BlockPos.ORIGIN)));
    for (final int slot : LOCK_PATTERN_SLOTS) {
      bench.getSlot(slot).setStack(new ItemStack(Items.IRON_INGOT, locks));
    }
    return bench;
  }

  private static void assertOneMatchingKeyPerLock(
      final TestContext context,
      final ServerPlayerEntity player,
      final CraftingScreenHandler bench,
      final int locks) {
    final List<ItemStack> held = new ArrayList<>(player.getInventory().main);
    held.add(bench.getCursorStack());
    final List<UUID> ids =
        held.stream()
            .filter(stack -> stack.getItem() instanceof LockItem)
            .map(stack -> LockIdentity.of(stack).orElseThrow())
            .toList();
    final int keys =
        held.stream()
            .filter(stack -> stack.getItem() instanceof KeyItem)
            .mapToInt(ItemStack::getCount)
            .sum();
    context.assertEquals(ids.size(), locks, "The bench should have made every lock");
    context.assertEquals(keys, locks, "Every lock should come with exactly one key");
    for (final UUID id : ids) {
      context.assertEquals(
          LockTestSupport.keysMatching(player, id), 1, "Every lock should have its own key");
    }
  }
}
