package com.grahambartley.heistcraft.compat.emi;

import com.grahambartley.heistcraft.compat.CraftingExample;
import com.grahambartley.heistcraft.compat.RecipeViewerInfo;
import dev.emi.emi.api.recipe.EmiRecipe;

public interface EmiRecipeBuilder {

  EmiRecipe info(RecipeViewerInfo info);

  EmiRecipe crafting(CraftingExample example);
}
