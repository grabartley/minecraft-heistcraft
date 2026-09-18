package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.MoreDoors;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class LockRecipes {

  public static final String KEY_COPYING_NAME = "key_copying";

  private static volatile KeyCopyingRecipeSerializer keyCopying;

  private LockRecipes() {}

  public static synchronized void register() {
    if (keyCopying != null) {
      return;
    }
    keyCopying =
        Registry.register(
            Registries.RECIPE_SERIALIZER,
            Identifier.of(MoreDoors.MOD_ID, KEY_COPYING_NAME),
            new KeyCopyingRecipeSerializer());
  }

  public static RecipeSerializer<KeyCopyingRecipe> keyCopying() {
    if (keyCopying == null) {
      throw new IllegalStateException("The key copying recipe serializer is not registered yet");
    }
    return keyCopying;
  }
}
