package com.grahambartley.heistcraft.compat.emi;

import com.grahambartley.heistcraft.compat.CraftingExample;
import com.grahambartley.heistcraft.compat.RecipeViewerInfo;
import com.grahambartley.heistcraft.gunsmith.recipe.GunsmithingDisplay;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;

public interface EmiRecipeBuilder {

  EmiRecipe info(RecipeViewerInfo info);

  EmiRecipe crafting(CraftingExample example);

  EmiRecipeCategory category(Identifier id, Item icon);

  EmiIngredient workstation(Item item);

  EmiRecipe gunsmithing(EmiRecipeCategory category, GunsmithingDisplay display);
}
