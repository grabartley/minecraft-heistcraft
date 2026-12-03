package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import com.grahambartley.heistcraft.tools.doormodel.preview.Docs;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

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
    for (final LeafSize size : LeafSize.all()) {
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
  void namesAPieceByWhatItHolds() {
    assertEquals(LeafWriter.name("{}"), LeafWriter.name("{}"));
    assertEquals(12, LeafWriter.name("{}").length());
    assertFalse(LeafWriter.name("{}").equals(LeafWriter.name("{ }")));
  }
}
