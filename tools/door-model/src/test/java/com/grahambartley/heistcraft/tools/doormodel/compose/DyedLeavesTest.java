package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DyedLeavesTest {

  private static final Map<String, Object> RECIPE =
      Recipes.of(
          "{'dyes':{'from':'minecraft:block/glass','to':'minecraft:block/<dye>_stained_glass'}}");

  @Test
  void theDyesAreUndyedThenTheSixteenColours() {
    assertEquals(17, DyedLeaves.DYES.size());
    assertEquals("undyed", DyedLeaves.DYES.get(0));
    assertEquals("black", DyedLeaves.DYES.get(16));
  }

  @Test
  void onlyARecipeNamingDyesIsDyed() {
    assertTrue(DyedLeaves.dyed(RECIPE));
    assertFalse(DyedLeaves.dyed(Recipes.of("{'particle':'x'}")));
  }

  @ParameterizedTest
  @CsvSource({
    "undyed, minecraft:block/glass",
    "red, minecraft:block/red_stained_glass",
    "light_blue, minecraft:block/light_blue_stained_glass"
  })
  void eachDyeHasItsOwnTexture(final String dye, final String texture) {
    assertEquals(texture, DyedLeaves.texture(RECIPE, dye));
  }

  @Test
  void refusesADyeThatIsNotADoorDye() {
    assertThrows(IllegalArgumentException.class, () -> DyedLeaves.texture(RECIPE, "teal"));
  }

  @Test
  void refusesADyedTextureWithNowhereForTheDye() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
            DyedLeaves.texture(
                Recipes.of("{'dyes':{'from':'minecraft:block/glass','to':'minecraft:block/x'}}"),
                "red"));
  }

  @Test
  void undyedPiecesSitInTheLeafFolderAndDyedOnesInAFolderPerDye() {
    assertEquals("", DyedLeaves.folder("undyed"));
    assertEquals("red/", DyedLeaves.folder("red"));
  }

  @Test
  void aChildRecolouresOnlyTheDyedSlots() {
    final Map<String, Object> piece =
        Map.of(
            "textures",
            Map.of(
                "t0", "minecraft:block/glass",
                "t1", "heistcraft:block/lead",
                "particle", "minecraft:block/glass"));
    final Map<String, Object> child =
        DyedLeaves.child(
            "s", "abc", piece, "minecraft:block/glass", "minecraft:block/red_stained_glass");
    assertEquals("heistcraft:block/leaf/s/abc", child.get("parent"));
    assertEquals(
        Map.of(
            "t0", "minecraft:block/red_stained_glass",
            "particle", "minecraft:block/red_stained_glass"),
        child.get("textures"));
  }

  @Test
  void aPieceWithNoDyedSlotIsAPlainChild() {
    final Map<String, Object> child =
        DyedLeaves.child(
            "s",
            "abc",
            Map.of("textures", Map.of("t0", "heistcraft:block/lead")),
            "minecraft:block/glass",
            "minecraft:block/red_stained_glass");
    assertEquals(Map.of("parent", "heistcraft:block/leaf/s/abc"), child);
  }

  @Test
  void theShippedStainedGlassDoorIsDyedLikeTheStainedGlassBlocks() {
    final Map<String, Object> recipe =
        JsonReader.object(Path.of("recipes", "stained_glass_door.json"));
    assertEquals("minecraft:block/glass", DyedLeaves.texture(recipe, "undyed"));
    assertEquals(
        List.of("minecraft:block/white_stained_glass", "minecraft:block/black_stained_glass"),
        List.of(DyedLeaves.texture(recipe, "white"), DyedLeaves.texture(recipe, "black")));
  }
}
