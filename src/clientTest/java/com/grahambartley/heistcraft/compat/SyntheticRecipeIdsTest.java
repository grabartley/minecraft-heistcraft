package com.grahambartley.heistcraft.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SyntheticRecipeIdsTest {

  @Test
  @DisplayName("an id sits under the mod, starts with a slash, and joins its parts")
  void joinsItsPartsUnderASlash() {
    assertEquals(
        Identifier.of("heistcraft", "/key_copying/heistcraft/iron_key_copy"),
        SyntheticRecipeIds.of("key_copying", "heistcraft", "iron_key_copy"));
  }

  @Test
  @DisplayName("an id with one part is the recipe name and that part")
  void takesASinglePart() {
    assertEquals(
        Identifier.of("heistcraft", "/info/glass_door"),
        SyntheticRecipeIds.of("info", "glass_door"));
  }
}
