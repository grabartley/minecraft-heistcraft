package com.grahambartley.heistcraft.dye;

import com.grahambartley.heistcraft.HeistCraft;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialRecipeSerializer;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class DoorDyeRecipes {

  public static final String DYEING_NAME = "door_dyeing";

  private static volatile RecipeSerializer<DoorDyeingRecipe> dyeing;

  private DoorDyeRecipes() {}

  public static synchronized void register() {
    if (dyeing != null) {
      return;
    }
    dyeing =
        Registry.register(
            Registries.RECIPE_SERIALIZER,
            Identifier.of(HeistCraft.MOD_ID, DYEING_NAME),
            new SpecialRecipeSerializer<>(DoorDyeingRecipe::new));
  }

  public static RecipeSerializer<DoorDyeingRecipe> dyeing() {
    if (dyeing == null) {
      throw new IllegalStateException("The door dyeing recipe serializer is not registered yet");
    }
    return dyeing;
  }
}
