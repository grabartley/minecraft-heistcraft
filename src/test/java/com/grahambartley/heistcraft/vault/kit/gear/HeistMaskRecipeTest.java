package com.grahambartley.heistcraft.vault.kit.gear;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.recipe.input.CraftingRecipeInput;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class HeistMaskRecipeTest {

  private static final HeistMaskRecipe RECIPE =
      new HeistMaskRecipe(CraftingRecipeCategory.EQUIPMENT);

  private static boolean matches(final Item... items) {
    final List<ItemStack> grid = new ArrayList<>();
    for (final Item item : items) {
      grid.add(new ItemStack(item));
    }
    while (grid.size() < 9) {
      grid.add(ItemStack.EMPTY);
    }
    return RECIPE.matches(CraftingRecipeInput.create(3, 3, grid), null);
  }

  @Test
  @DisplayName("3 leather and any one dye make a mask, in any order")
  void threeLeatherAndADye() {
    assertTrue(matches(Items.LEATHER, Items.LEATHER, Items.LEATHER, Items.BLACK_DYE));
    assertTrue(matches(Items.RED_DYE, Items.LEATHER, Items.LEATHER, Items.LEATHER));
  }

  @Test
  @DisplayName("no dye, two dyes, or the wrong amount of leather make nothing")
  void wrongMixes() {
    assertFalse(matches(Items.LEATHER, Items.LEATHER, Items.LEATHER));
    assertFalse(matches(Items.LEATHER, Items.LEATHER, Items.BLACK_DYE));
    assertFalse(
        matches(Items.LEATHER, Items.LEATHER, Items.LEATHER, Items.LEATHER, Items.BLACK_DYE));
    assertFalse(
        matches(Items.LEATHER, Items.LEATHER, Items.LEATHER, Items.BLACK_DYE, Items.RED_DYE));
  }

  @Test
  @DisplayName("anything else in the grid spoils the recipe")
  void strayItem() {
    assertFalse(
        matches(Items.LEATHER, Items.LEATHER, Items.LEATHER, Items.BLACK_DYE, Items.STRING));
  }

  @Test
  @DisplayName("it fits any grid with room for 4 items")
  void fits() {
    assertTrue(RECIPE.fits(2, 2));
    assertFalse(RECIPE.fits(1, 3));
  }
}
