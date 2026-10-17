package com.grahambartley.moredoors.compat.emi;

import com.grahambartley.moredoors.compat.CraftingExample;
import com.grahambartley.moredoors.compat.RecipeViewerInfo;
import dev.emi.emi.api.recipe.EmiRecipe;

public interface EmiRecipeBuilder {

  EmiRecipe info(RecipeViewerInfo info);

  EmiRecipe crafting(CraftingExample example);
}
