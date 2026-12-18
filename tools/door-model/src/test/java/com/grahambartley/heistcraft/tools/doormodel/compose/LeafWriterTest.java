package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.leaf.LeafGrid;
import com.grahambartley.heistcraft.tools.common.JsonReader;
import com.grahambartley.heistcraft.tools.doormodel.hatch.HatchBlockstate;
import com.grahambartley.heistcraft.tools.doormodel.hatch.HatchDisplay;
import com.grahambartley.heistcraft.tools.doormodel.preview.Docs;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class LeafWriterTest {

  private static final Map<String, Object> RECIPE =
      Recipes.of(
          "{'particle':'minecraft:block/oak_planks','layout':{'stile':2,'topRail':2,"
              + "'bottomRail':2},'parts':[{'part':'slab','material':'@v:block/oak_planks'},"
              + "{'part':'frame','material':'@v:block/spruce_planks'}]}");

  @Test
  void writesAnIndexOfEverySizeAndOnlyThePiecesItNames(@TempDir final Path assets)
      throws IOException {
    final Path folder = assets.resolve("models/block/leaf/test_door");
    Files.createDirectories(folder);
    Files.writeString(folder.resolve("stale.json"), "{}");

    final int written = LeafWriter.write("test_door", RECIPE, assets);

    final Map<String, Object> sizes =
        Docs.map(JsonReader.object(assets.resolve("door_leaves/test_door.json")).get("sizes"));
    assertEquals(20, sizes.size());
    final Set<Object> named = new HashSet<>();
    for (final LeafSize size : LeafFrame.STANDING.sizes()) {
      final Map<String, Object> hinges = Docs.map(sizes.get(size.id()));
      for (final String hinge : List.of("left", "right")) {
        final List<Object> grid = Docs.list(hinges.get(hinge));
        assertEquals(size.width() * size.height(), grid.size(), size.id());
        named.addAll(grid);
      }
    }
    final Set<Object> files = new HashSet<>();
    try (Stream<Path> listed = Files.list(folder)) {
      listed.forEach(file -> files.add(file.getFileName().toString().replace(".json", "")));
    }
    assertEquals(named, files);
    assertEquals(named.size(), written);
    assertFalse(files.contains("stale"));
    assertTrue(written < 80, "cells that match share one piece");
  }

  @Test
  void writesGrowthForEverySizeAtTheLargestHeightOrWidthOnly(@TempDir final Path assets) {
    LeafWriter.write("test_door", RECIPE, assets);
    final Map<String, Object> sizes =
        Docs.map(JsonReader.object(assets.resolve("door_leaves/test_door.json")).get("sizes"));
    for (final LeafSize size : LeafFrame.STANDING.sizes()) {
      final Object grow = Docs.map(sizes.get(size.id())).get(LeafGrid.GROW);
      final boolean largest = size.width() == LeafSize.WIDEST || size.height() == LeafSize.TALLEST;
      assertEquals(largest, grow != null, size.id());
    }
  }

  @Test
  void aPlainLeafGrowsAtEveryInnerSeamIntoPiecesLikeItsOwnRows(@TempDir final Path assets)
      throws IOException {
    LeafWriter.write("test_door", RECIPE, assets);
    final Map<String, Object> size =
        Docs.map(
            Docs.map(JsonReader.object(assets.resolve("door_leaves/test_door.json")).get("sizes"))
                .get("5x5"));
    final Map<String, Object> grow = Docs.map(size.get(LeafGrid.GROW));
    assertEquals(List.of(List.of(1L, 2L, 3L, 4L)), grow.get("rows"));
    assertEquals(List.of(List.of(1L, 2L, 3L, 4L)), grow.get("columns"));
    for (final String hinge : List.of("left", "right")) {
      final List<Object> grid = Docs.list(size.get(hinge));
      final Map<String, Object> grown = Docs.map(grow.get(hinge));
      assertEquals(4 * 5 + 4 * 5 + 4 * 4, grown.size());
      assertEquals(grid.get(2 * 5), grown.get("0,g2"), hinge);
      assertEquals(grid.get(5 + 2), grown.get("g2,1"), hinge);
      assertEquals(grid.get(2 * 5 + 2), grown.get("g3,g3"), hinge);
      for (final Object name : grown.values()) {
        assertTrue(
            Files.isRegularFile(assets.resolve("models/block/leaf/test_door/" + name + ".json")),
            hinge + " " + name);
      }
    }
  }

  @Test
  void aRecipeWithAFlapAlsoWritesOneFlapCutPerColumnOnEachHinge(@TempDir final Path assets) {
    final Map<String, Object> recipe = new java.util.LinkedHashMap<>(RECIPE);
    recipe.put(
        "flap", List.of(Recipes.of("{'part':'flap','material':'@v:block/dark_oak_planks'}")));
    LeafWriter.write("test_door", recipe, assets);
    final Map<String, Object> sizes =
        Docs.map(JsonReader.object(assets.resolve("door_leaves/test_door.json")).get("sizes"));
    for (final LeafSize size : LeafFrame.STANDING.sizes()) {
      final Map<String, Object> flaps = Docs.map(Docs.map(sizes.get(size.id())).get("flap"));
      for (final String hinge : List.of("left", "right")) {
        final List<Object> cuts = Docs.list(flaps.get(hinge));
        assertEquals(size.width(), cuts.size(), size.id());
        final List<Object> grid = Docs.list(Docs.map(sizes.get(size.id())).get(hinge));
        for (int column = 0; column < size.width(); column++) {
          assertTrue(
              Files.isRegularFile(
                  assets.resolve("models/block/leaf/test_door/" + cuts.get(column) + ".json")));
          assertFalse(grid.get(column).equals(cuts.get(column)), size.id() + " " + column);
        }
      }
    }
  }

  @Test
  void aDyedRecipeWritesEveryPieceOnceMoreForEachDye(@TempDir final Path assets)
      throws IOException {
    final Map<String, Object> recipe = new java.util.LinkedHashMap<>(RECIPE);
    recipe.put(
        DyedLeaves.KEY,
        Map.of("from", "minecraft:block/oak_planks", "to", "minecraft:block/<dye>_wool"));
    final int written = LeafWriter.write("test_door", recipe, assets);
    final Map<String, Object> index =
        JsonReader.object(assets.resolve("door_leaves/test_door.json"));
    assertEquals(DyedLeaves.COLOURS, index.get(DyedLeaves.KEY));
    final Path folder = assets.resolve("models/block/leaf/test_door");
    for (final String dye : DyedLeaves.COLOURS) {
      assertEquals(written, names(folder.resolve(dye)).size(), dye);
    }
  }

  @Test
  void anUnhingedRecipeWritesOnlyTheLeftPiecesAndSaysSo(@TempDir final Path assets) {
    final Map<String, Object> recipe = new HashMap<>(RECIPE);
    recipe.put(LeafComposer.HINGED, false);
    LeafWriter.write("test_door", recipe, assets);
    final Map<String, Object> index =
        JsonReader.object(assets.resolve("door_leaves/test_door.json"));
    assertEquals(false, index.get(LeafGrid.HINGED));
    for (final Object hinges : Docs.map(index.get("sizes")).values()) {
      assertFalse(Docs.map(hinges).containsKey("right"));
      final Object grow = Docs.map(hinges).get(LeafGrid.GROW);
      if (grow != null) {
        assertFalse(Docs.map(grow).containsKey("right"));
      }
    }
  }

  @Test
  void aFlatRecipeWritesEveryHatchSizeWithItsItemAndFloorRail(@TempDir final Path assets) {
    final Map<String, Object> recipe = new HashMap<>(RECIPE);
    recipe.put("flat", true);
    LeafWriter.write("test_hatch", recipe, assets);
    final Map<String, Object> index =
        JsonReader.object(assets.resolve("door_leaves/test_hatch.json"));
    final Map<String, Object> sizes = Docs.map(index.get("sizes"));
    assertEquals(25, sizes.size());
    assertEquals(false, index.get(LeafGrid.HINGED));
    final Object wholeLeaf = Docs.list(Docs.map(sizes.get("1x1")).get("left")).get(0);
    final Map<String, Object> item =
        JsonReader.object(assets.resolve("models/item/test_hatch.json"));
    assertEquals("heistcraft:block/leaf/test_hatch/" + wholeLeaf, item.get("parent"));
    assertEquals(HatchDisplay.DISPLAY.keySet(), Docs.map(item.get("display")).keySet());
    assertTrue(Files.isRegularFile(assets.resolve("models/block/test_hatch_hinge.json")));
    final Map<String, Object> variants =
        Docs.map(JsonReader.object(assets.resolve("blockstates/test_hatch.json")).get("variants"));
    assertEquals(HatchBlockstate.composed("test_hatch").get("variants"), variants);
  }

  @Test
  void aStandingRecipeWritesNoHatchModels(@TempDir final Path assets) {
    LeafWriter.write("test_door", RECIPE, assets);
    assertFalse(Files.exists(assets.resolve("models/item/test_door.json")));
    assertFalse(Files.exists(assets.resolve("models/block/test_door_hinge.json")));
  }

  @Test
  void aStandingRecipeDrawsNothingFromItsBlockstateButItsParticle(@TempDir final Path assets) {
    LeafWriter.write("test_door", RECIPE, assets);
    assertEquals(
        Map.of("variants", Map.of("", Map.of("model", "heistcraft:block/test_door"))),
        JsonReader.object(assets.resolve("blockstates/test_door.json")));
    assertEquals(
        Map.of("textures", Map.of("particle", RECIPE.get("particle"))),
        JsonReader.object(assets.resolve("models/block/test_door.json")));
  }

  @Test
  void anUndyedRecipeNamesNoDyes(@TempDir final Path assets) {
    LeafWriter.write("test_door", RECIPE, assets);
    assertFalse(
        JsonReader.object(assets.resolve("door_leaves/test_door.json"))
            .containsKey(DyedLeaves.KEY));
  }

  @Test
  void aRecipeWithNoFlapWritesNoFlapCuts(@TempDir final Path assets) {
    LeafWriter.write("test_door", RECIPE, assets);
    final Map<String, Object> sizes =
        Docs.map(JsonReader.object(assets.resolve("door_leaves/test_door.json")).get("sizes"));
    assertFalse(Docs.map(sizes.get("1x2")).containsKey("flap"));
  }

  @ParameterizedTest
  @MethodSource("recipes")
  void theShippedLeavesAreWhatTheRecipeComposesToday(final String style, @TempDir final Path assets)
      throws IOException {
    final Path shipped = Path.of("../../src/main/resources/assets/heistcraft");
    LeafWriter.write(style, JsonReader.object(Path.of("recipes", style + ".json")), assets);
    assertEquals(
        Files.readString(shipped.resolve("door_leaves/" + style + ".json")),
        Files.readString(assets.resolve("door_leaves/" + style + ".json")));
    final List<String> composed = names(assets.resolve("models/block/leaf/" + style));
    assertEquals(names(shipped.resolve("models/block/leaf/" + style)), composed);
    for (final String name : composed) {
      assertEquals(
          Files.readString(shipped.resolve("models/block/leaf/" + style + "/" + name)),
          Files.readString(assets.resolve("models/block/leaf/" + style + "/" + name)),
          name);
    }
    if (LeafFrame.of(JsonReader.object(Path.of("recipes", style + ".json"))) == LeafFrame.FLAT) {
      for (final String model :
          List.of("models/item/" + style + ".json", "models/block/" + style + "_hinge.json")) {
        assertEquals(
            Files.readString(shipped.resolve(model)),
            Files.readString(assets.resolve(model)),
            model);
      }
    }
  }

  static Stream<String> recipes() throws IOException {
    return names(Path.of("recipes")).stream().map(name -> name.replace(".json", ""));
  }

  private static List<String> names(final Path folder) throws IOException {
    try (Stream<Path> listed = Files.walk(folder)) {
      return listed
          .filter(Files::isRegularFile)
          .map(file -> folder.relativize(file).toString())
          .sorted()
          .toList();
    }
  }

  @Test
  void namesAPieceByWhatItHolds() {
    assertEquals(LeafWriter.name("{}"), LeafWriter.name("{}"));
    assertEquals(12, LeafWriter.name("{}").length());
    assertFalse(LeafWriter.name("{}").equals(LeafWriter.name("{ }")));
  }
}
