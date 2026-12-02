package com.grahambartley.heistcraft.dye;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.recipe.book.CraftingRecipeCategory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DoorDyeingRecipeTest {

  @Test
  @DisplayName("it needs room for a door and a dye")
  void itNeedsRoomForADoorAndADye() {
    final DoorDyeingRecipe recipe = new DoorDyeingRecipe(CraftingRecipeCategory.MISC);

    assertFalse(recipe.fits(1, 1));
    assertTrue(recipe.fits(2, 1));
    assertTrue(recipe.fits(1, 2));
    assertTrue(recipe.fits(3, 3));
  }
}
