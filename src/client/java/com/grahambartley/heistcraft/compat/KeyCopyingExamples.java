package com.grahambartley.heistcraft.compat;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.lock.KeyCopyingRecipe;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockRecipes;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import net.minecraft.util.Identifier;

public final class KeyCopyingExamples {

  public static final UUID EXAMPLE_LOCK =
      UUID.nameUUIDFromBytes(
          (HeistCraft.MOD_ID + ":recipe-viewer-example-lock").getBytes(StandardCharsets.UTF_8));

  private KeyCopyingExamples() {}

  public static CraftingExample forRecipe(
      final Identifier id, final KeyCopyingRecipe recipe, final ExampleStacks stacks) {
    return new CraftingExample(
        SyntheticRecipeIds.of(LockRecipes.KEY_COPYING_NAME, id.getNamespace(), id.getPath()),
        List.of(
            LockItems.keys().stream().map(key -> stacks.cut(key.metal(), EXAMPLE_LOCK)).toList(),
            stacks.matching(recipe.metal())),
        stacks.cut(recipe.result().metal(), EXAMPLE_LOCK));
  }
}
