package com.grahambartley.moredoors.compat;

import static org.mockito.Mockito.mock;

import com.grahambartley.moredoors.lock.KeyCopyingRecipe;
import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockMetal;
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
