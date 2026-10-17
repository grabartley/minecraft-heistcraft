package com.grahambartley.moredoors.compat;

import com.grahambartley.moredoors.MoreDoors;
import net.minecraft.util.Identifier;

public final class SyntheticRecipeIds {

  private SyntheticRecipeIds() {}

  public static Identifier of(final String recipeName, final String... parts) {
    return Identifier.of(MoreDoors.MOD_ID, "/" + recipeName + "/" + String.join("/", parts));
  }
}
