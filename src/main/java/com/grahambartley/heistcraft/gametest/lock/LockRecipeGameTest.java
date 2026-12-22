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
