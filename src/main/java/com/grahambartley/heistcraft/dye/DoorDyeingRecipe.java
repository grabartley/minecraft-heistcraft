package com.grahambartley.heistcraft.dye;

import net.minecraft.item.ItemStack;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialCraftingRecipe;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.world.World;

public class DoorDyeingRecipe extends SpecialCraftingRecipe {

  public DoorDyeingRecipe(final CraftingRecipeCategory category) {
    super(category);
  }

  @Override
  public boolean matches(final CraftingRecipeInput input, final World world) {
    return DoorDyeing.of(input.getStacks()).isPresent();
  }

  @Override
  public ItemStack craft(
      final CraftingRecipeInput input, final RegistryWrapper.WrapperLookup lookup) {
    return DoorDyeing.of(input.getStacks()).map(DoorDyeing::result).orElse(ItemStack.EMPTY);
  }

  @Override
  public boolean fits(final int width, final int height) {
    return width * height >= DoorDyeing.INGREDIENTS;
  }

  @Override
  public RecipeSerializer<?> getSerializer() {
    return DoorDyeRecipes.dyeing();
  }
}
