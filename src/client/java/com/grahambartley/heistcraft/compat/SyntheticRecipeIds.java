package com.grahambartley.heistcraft.compat;

import com.grahambartley.heistcraft.HeistCraft;
import net.minecraft.util.Identifier;

public final class SyntheticRecipeIds {

  private SyntheticRecipeIds() {}

  public static Identifier of(final String recipeName, final String... parts) {
    return Identifier.of(HeistCraft.MOD_ID, "/" + recipeName + "/" + String.join("/", parts));
  }
}
