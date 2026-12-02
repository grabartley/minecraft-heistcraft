package com.grahambartley.heistcraft.compat.jei;

import com.grahambartley.heistcraft.compat.CraftingExample;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.recipe.ShapelessRecipe;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.util.collection.DefaultedList;

public final class JeiShapelessExamples {

  private static final String NO_GROUP = "";

  private JeiShapelessExamples() {}

  public static RecipeEntry<CraftingRecipe> of(final CraftingExample example) {
    final DefaultedList<Ingredient> ingredients =
        DefaultedList.copyOf(
            Ingredient.EMPTY,
            example.inputs().stream()
                .map(stacks -> Ingredient.ofStacks(stacks.stream()))
                .toArray(Ingredient[]::new));
    return new RecipeEntry<>(
        example.id(),
        new ShapelessRecipe(NO_GROUP, CraftingRecipeCategory.MISC, example.output(), ingredients));
  }
}
