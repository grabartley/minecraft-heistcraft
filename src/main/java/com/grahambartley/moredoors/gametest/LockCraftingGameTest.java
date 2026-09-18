package com.grahambartley.moredoors.gametest;

import com.grahambartley.moredoors.lock.KeyItem;
import com.grahambartley.moredoors.lock.LockIdentity;
import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockMetal;
import java.util.UUID;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.SmithingRecipe;
import net.minecraft.recipe.input.SmithingRecipeInput;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;

public final class LockCraftingGameTest implements FabricGameTest {

  private static final String BATCH = "lock-crafting";
  private static final int TICK_LIMIT = 20;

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
        keysMatching(player, id), 1, "Crafting a lock should hand over exactly one matching key");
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

  private static int keysMatching(final ServerPlayerEntity player, final UUID id) {
    int found = 0;
    for (final ItemStack stack : player.getInventory().main) {
      if (stack.getItem() == LockItems.key(LockMetal.IRON) && LockIdentity.matches(stack, id)) {
        found += stack.getCount();
      }
    }
    return found;
  }
}
