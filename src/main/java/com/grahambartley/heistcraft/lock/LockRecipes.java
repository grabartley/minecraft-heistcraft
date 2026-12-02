package com.grahambartley.heistcraft.lock;

import com.grahambartley.heistcraft.HeistCraft;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.recipe.SpecialRecipeSerializer;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class LockRecipes {

  public static final String KEY_COPYING_NAME = "key_copying";
  public static final String ALARM_LOCK_NAME = "alarm_lock";

  private static volatile KeyCopyingRecipeSerializer keyCopying;
  private static volatile SpecialRecipeSerializer<AlarmLockRecipe> alarmLock;

  private LockRecipes() {}

  public static synchronized void register() {
    if (keyCopying != null) {
      return;
    }
    keyCopying =
        Registry.register(
            Registries.RECIPE_SERIALIZER,
            Identifier.of(HeistCraft.MOD_ID, KEY_COPYING_NAME),
            new KeyCopyingRecipeSerializer());
    alarmLock =
        Registry.register(
            Registries.RECIPE_SERIALIZER,
            Identifier.of(HeistCraft.MOD_ID, ALARM_LOCK_NAME),
            new SpecialRecipeSerializer<>(AlarmLockRecipe::new));
  }

  public static RecipeSerializer<AlarmLockRecipe> alarmLock() {
    if (alarmLock == null) {
      throw new IllegalStateException("The alarm lock recipe serializer is not registered yet");
    }
    return alarmLock;
  }

  public static RecipeSerializer<KeyCopyingRecipe> keyCopying() {
    if (keyCopying == null) {
      throw new IllegalStateException("The key copying recipe serializer is not registered yet");
    }
    return keyCopying;
  }
}
