package com.grahambartley.moredoors.compat;

import com.grahambartley.moredoors.MoreDoors;
import com.grahambartley.moredoors.lock.KeyCopyingRecipe;
import com.grahambartley.moredoors.lock.LockItems;
import com.grahambartley.moredoors.lock.LockRecipes;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import net.minecraft.util.Identifier;

public final class KeyCopyingExamples {

  public static final UUID EXAMPLE_LOCK =
      UUID.nameUUIDFromBytes(
          "more-doors:recipe-viewer-example-lock".getBytes(StandardCharsets.UTF_8));

  private static final String ID_PREFIX = "/" + LockRecipes.KEY_COPYING_NAME + "/";

  private KeyCopyingExamples() {}

  public static CraftingExample forRecipe(
      final Identifier id, final KeyCopyingRecipe recipe, final ExampleStacks stacks) {
    return new CraftingExample(
        Identifier.of(MoreDoors.MOD_ID, ID_PREFIX + id.getNamespace() + "/" + id.getPath()),
        List.of(
            LockItems.keys().stream().map(key -> stacks.cut(key.metal(), EXAMPLE_LOCK)).toList(),
            stacks.matching(recipe.metal())),
        stacks.cut(recipe.result().metal(), EXAMPLE_LOCK));
  }
}
