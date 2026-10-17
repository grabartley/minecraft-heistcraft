package com.grahambartley.moredoors.compat.jei;

import com.grahambartley.moredoors.compat.CraftingExample;
import com.grahambartley.moredoors.compat.ExampleStacks;
import com.grahambartley.moredoors.compat.KeyCopyingExamples;
import com.grahambartley.moredoors.lock.KeyCopyingRecipe;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import net.minecraft.recipe.RecipeEntry;

public final class KeyCopyingJeiExtension implements ICraftingCategoryExtension<KeyCopyingRecipe> {

  private static final int SHAPELESS = 0;

  private final ExampleStacks stacks;

  public KeyCopyingJeiExtension(final ExampleStacks stacks) {
    this.stacks = stacks;
  }

  @Override
  public void setRecipe(
      final RecipeEntry<KeyCopyingRecipe> recipe,
      final IRecipeLayoutBuilder builder,
      final ICraftingGridHelper grid,
      final IFocusGroup focuses) {
    final CraftingExample example =
        KeyCopyingExamples.forRecipe(recipe.id(), recipe.value(), stacks);
    grid.createAndSetInputs(builder, example.inputs(), SHAPELESS, SHAPELESS);
    grid.createAndSetOutputs(builder, List.of(example.output()));
  }
}
