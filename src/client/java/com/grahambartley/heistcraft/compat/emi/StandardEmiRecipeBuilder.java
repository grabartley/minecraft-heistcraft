package com.grahambartley.heistcraft.compat.emi;

import com.grahambartley.heistcraft.compat.CraftingExample;
import com.grahambartley.heistcraft.compat.RecipeViewerInfo;
import com.grahambartley.heistcraft.gunsmith.recipe.GunsmithingDisplay;
import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;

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

  @Override
  public EmiRecipeCategory category(final Identifier id, final Item icon) {
    return new EmiRecipeCategory(id, EmiStack.of(icon));
  }

  @Override
  public EmiIngredient workstation(final Item item) {
    return EmiStack.of(item);
  }

  @Override
  public EmiRecipe gunsmithing(final EmiRecipeCategory category, final GunsmithingDisplay display) {
    return new GunsmithingEmiRecipe(category, display);
  }
}
