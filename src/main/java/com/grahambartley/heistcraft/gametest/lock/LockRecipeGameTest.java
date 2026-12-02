package com.grahambartley.heistcraft.gametest.lock;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.lock.KeyCopyingRecipe;
import com.grahambartley.heistcraft.lock.LockIdentity;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.RecipeManager;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;

public final class LockRecipeGameTest implements FabricGameTest {

  private static final String BATCH = "lock-recipes";
  private static final int TICK_LIMIT = 20;

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void everyLockKeyringPickAndCopyingRecipeLoads(TestContext context) {
    final RecipeManager recipes = context.getWorld().getRecipeManager();

    for (final LockMetal metal : LockMetal.softestFirst()) {
      assertLoaded(context, recipes, metal.lockName());
      assertLoaded(context, recipes, metal.metal() + "_key_copy");
    }
    assertLoaded(context, recipes, LockItems.KEYRING_NAME);
    assertLoaded(context, recipes, LockItems.LOCKPICK_NAME);
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aKeyAndAMetalBarMatchTheCopyingRecipeOnTheBench(TestContext context) {
    final CraftingRecipeInput grid =
        LockTestSupport.grid(
            LockTestSupport.key(LockMetal.IRON, LockTestSupport.FIRST),
            new ItemStack(Items.GOLD_INGOT));

    final ItemStack copy = craftOn(context, grid);

    context.assertTrue(
        copy.getItem() == LockItems.key(LockMetal.GOLD),
        "A key crafted with a gold ingot should come out as a gold key");
    context.assertTrue(
        LockIdentity.matches(copy, LockTestSupport.FIRST),
        "A copy should carry the id of the key it was cut from");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void everyMetalCopiesAKeyIntoItsOwnStyle(TestContext context) {
    for (final LockMetal metal : LockMetal.softestFirst()) {
      final CraftingRecipeInput grid =
          LockTestSupport.grid(
              LockTestSupport.key(LockMetal.NETHERITE, LockTestSupport.SECOND), bar(metal));

      final ItemStack copy = craftOn(context, grid);

      context.assertTrue(
          copy.getItem() == LockItems.key(metal),
          "A key copied with " + metal.metal() + " should be styled in " + metal.metal());
      context.assertTrue(
          LockIdentity.matches(copy, LockTestSupport.SECOND),
          "A copy should open the same lock whatever metal it is styled in");
    }
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void theOriginalKeyIsHandedBackRatherThanConsumed(TestContext context) {
    final CraftingRecipeInput grid =
        LockTestSupport.grid(
            LockTestSupport.key(LockMetal.IRON, LockTestSupport.FIRST),
            new ItemStack(Items.GOLD_INGOT));
    final RecipeEntry<CraftingRecipe> recipe = matchOn(context, grid).orElseThrow();

    final DefaultedList<ItemStack> remainder = recipe.value().getRemainder(grid);

    context.assertTrue(
        LockIdentity.matches(remainder.get(0), LockTestSupport.FIRST),
        "The original key should be handed back to the player");
    context.assertTrue(remainder.get(1).isEmpty(), "The metal bar should be consumed");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aKeyCutToNoLockCannotBeCopied(TestContext context) {
    final CraftingRecipeInput grid =
        LockTestSupport.grid(
            new ItemStack(LockItems.key(LockMetal.IRON)), new ItemStack(Items.GOLD_INGOT));

    context.assertTrue(
        matchOn(context, grid).isEmpty(), "A key that opens nothing should not be copyable");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aKeyOrAMetalBarAloneIsNotACopyingRecipe(TestContext context) {
    context.assertTrue(
        matchOn(
                context,
                LockTestSupport.grid(LockTestSupport.key(LockMetal.IRON, LockTestSupport.FIRST)))
            .isEmpty(),
        "A key on its own should not copy itself");
    context.assertTrue(
        matchOn(context, LockTestSupport.grid(new ItemStack(Items.GOLD_INGOT))).isEmpty(),
        "A metal bar on its own should not cut a key");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anythingElseOnTheBenchBreaksTheCopyingRecipe(TestContext context) {
    final CraftingRecipeInput grid =
        LockTestSupport.grid(
            LockTestSupport.key(LockMetal.IRON, LockTestSupport.FIRST),
            new ItemStack(Items.GOLD_INGOT),
            new ItemStack(Items.STICK));

    context.assertTrue(
        matchOn(context, grid).isEmpty(), "A third item on the bench should break the match");
    context.complete();
  }

  @GameTest(templateName = FabricGameTest.EMPTY_STRUCTURE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aRecipeViewerIsShownTheKeyAndTheMetalThatCopiesIt(TestContext context) {
    final CraftingRecipeInput grid =
        LockTestSupport.grid(
            LockTestSupport.key(LockMetal.IRON, LockTestSupport.FIRST),
            new ItemStack(Items.GOLD_INGOT));
    final CraftingRecipe recipe = matchOn(context, grid).orElseThrow().value();

    context.assertEquals(
        recipe.getIngredients().size(),
        KeyCopyingRecipe.SLOTS_NEEDED,
        "A viewer should be shown both slots the recipe uses");
    context.assertTrue(
        recipe
            .getIngredients()
            .get(0)
            .test(LockTestSupport.key(LockMetal.NETHERITE, LockTestSupport.FIRST)),
        "Any key should satisfy the key slot a viewer is shown");
    context.assertTrue(
        recipe.getResult(context.getWorld().getRegistryManager()).getItem()
            == LockItems.key(LockMetal.GOLD),
        "A viewer should be shown the key the recipe produces");
    context.complete();
  }

  private static ItemStack bar(final LockMetal metal) {
    return switch (metal) {
      case GOLD -> new ItemStack(Items.GOLD_INGOT);
      case COPPER -> new ItemStack(Items.COPPER_INGOT);
      case IRON -> new ItemStack(Items.IRON_INGOT);
      case DIAMOND -> new ItemStack(Items.DIAMOND);
      case NETHERITE -> new ItemStack(Items.NETHERITE_INGOT);
    };
  }

  private static Optional<RecipeEntry<CraftingRecipe>> matchOn(
      final TestContext context, final CraftingRecipeInput grid) {
    return context
        .getWorld()
        .getRecipeManager()
        .getFirstMatch(RecipeType.CRAFTING, grid, context.getWorld())
        .filter(entry -> entry.value() instanceof KeyCopyingRecipe);
  }

  private static ItemStack craftOn(final TestContext context, final CraftingRecipeInput grid) {
    return matchOn(context, grid)
        .map(entry -> entry.value().craft(grid, context.getWorld().getRegistryManager()))
        .orElse(ItemStack.EMPTY);
  }

  private static void assertLoaded(
      final TestContext context, final RecipeManager recipes, final String name) {
    context.assertTrue(
        recipes.get(Identifier.of(HeistCraft.MOD_ID, name)).isPresent(),
        "The " + name + " recipe should have loaded from the mod's data");
  }
}
