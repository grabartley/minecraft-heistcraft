package com.grahambartley.heistcraft.compat.jei;

import com.grahambartley.heistcraft.compat.CraftingExample;
import com.grahambartley.heistcraft.compat.ExampleStacks;
import com.grahambartley.heistcraft.compat.KeyCopyingExamples;
import com.grahambartley.heistcraft.lock.KeyCopyingRecipe;
import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import net.minecraft.recipe.RecipeEntry;

public final class KeyCopyingJeiExtension implements ICraftingCategoryExtension<KeyCopyingRecipe> {

  private static final int SHAPELESS_WIDTH = 0;
  private static final int SHAPELESS_HEIGHT = 0;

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
    grid.createAndSetInputs(builder, example.inputs(), SHAPELESS_WIDTH, SHAPELESS_HEIGHT);
    grid.createAndSetOutputs(builder, List.of(example.output()));
  }
}
