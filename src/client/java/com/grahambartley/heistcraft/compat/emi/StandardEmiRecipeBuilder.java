package com.grahambartley.heistcraft.compat.emi;

import com.grahambartley.heistcraft.compat.CraftingExample;
import com.grahambartley.heistcraft.compat.RecipeViewerInfo;
import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import java.util.List;

public final class StandardEmiRecipeBuilder implements EmiRecipeBuilder {

  private static final boolean SHAPELESS = true;

  @Override
  public EmiRecipe info(final RecipeViewerInfo info) {
    return new EmiInfoRecipe(List.of(EmiStack.of(info.item())), info.lines(), info.id());
  }

  @Override
  public EmiRecipe crafting(final CraftingExample example) {
    return new EmiCraftingRecipe(
        example.inputs().stream()
            .map(stacks -> EmiIngredient.of(stacks.stream().map(EmiStack::of).toList()))
            .toList(),
        EmiStack.of(example.output()),
        example.id(),
        SHAPELESS);
  }
}
