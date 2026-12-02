package com.grahambartley.heistcraft.compat;

import static org.mockito.Mockito.mock;

import com.grahambartley.heistcraft.lock.KeyCopyingRecipe;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.book.CraftingRecipeCategory;

public final class TestLocks {

  private TestLocks() {}

  public static void registerUnbound() {
    LockItems.register((id, item) -> {});
  }

  public static KeyCopyingRecipe copying(final LockMetal result) {
    return new KeyCopyingRecipe(
        CraftingRecipeCategory.MISC, mock(Ingredient.class), LockItems.key(result));
  }
}
