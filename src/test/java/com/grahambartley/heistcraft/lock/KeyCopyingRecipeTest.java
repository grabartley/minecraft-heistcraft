package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.util.collection.DefaultedList;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class KeyCopyingRecipeTest {

  private KeyCopyingRecipe recipe;

  @BeforeAll
  static void register() {
    LockStacks.register();
  }

  @BeforeEach
  void goldKeyFromGold() {
    recipe =
        new KeyCopyingRecipe(
            CraftingRecipeCategory.MISC,
            Ingredient.ofItems(Items.GOLD_INGOT),
            LockItems.key(LockMetal.GOLD));
  }

  private static CraftingRecipeInput grid(final ItemStack... stacks) {
    return CraftingRecipeInput.create(stacks.length, 1, List.of(stacks));
  }

  private static ItemStack ironKey() {
    return LockStacks.key(LockMetal.IRON, LockStacks.FIRST);
  }

  private static ItemStack gold() {
    return new ItemStack(Items.GOLD_INGOT);
  }

  @Test
  @DisplayName("a key and a bar cut a copy with the same id in the bar's metal")
  void aKeyAndABarCutACopy() {
    final CraftingRecipeInput grid = grid(ironKey(), gold());

    assertTrue(recipe.matches(grid, null));
    final ItemStack copy = recipe.craft(grid, null);
    assertSame(LockItems.key(LockMetal.GOLD), copy.getItem());
    assertTrue(LockIdentity.matches(copy, LockStacks.FIRST));
  }

  @Test
  @DisplayName("the original key comes back and the bar is used up")
  void theOriginalKeyComesBack() {
    final DefaultedList<ItemStack> left = recipe.getRemainder(grid(ironKey(), gold()));

    assertTrue(LockIdentity.matches(left.get(0), LockStacks.FIRST));
    assertTrue(left.get(1).isEmpty());
  }

  @Test
  @DisplayName("a blank key, a key alone, a bar alone or a third item do not match")
  void anythingElseDoesNotMatch() {
    assertFalse(recipe.matches(grid(new ItemStack(LockItems.key(LockMetal.IRON)), gold()), null));
    assertFalse(recipe.matches(grid(ironKey()), null));
    assertFalse(recipe.matches(grid(gold()), null));
    assertFalse(recipe.matches(grid(ironKey(), gold(), new ItemStack(Items.STICK)), null));
  }

  @Test
  @DisplayName("a recipe viewer is shown any key, the bar, and the key it makes")
  void aViewerSeesBothSlotsAndTheResult() {
    assertEquals(KeyCopyingRecipe.SLOTS_NEEDED, recipe.getIngredients().size());
    assertTrue(
        recipe.getIngredients().get(0).test(LockStacks.key(LockMetal.NETHERITE, LockStacks.FIRST)));
    assertTrue(recipe.getIngredients().get(1).test(gold()));
    assertSame(LockItems.key(LockMetal.GOLD), recipe.getResult(null).getItem());
  }
}
