package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class LeafComposerTest {

  private static final Map<String, Object> RECIPE =
      Recipes.of(
          "{'layout':{'stile':2,'topRail':2,'bottomRail':2},'parts':["
              + "{'part':'slab','material':'s'},"
              + "{'part':'frame','material':'f'},"
              + "{'part':'crest','material':'c','size':4,"
              + "'when':{'by':'width','values':[0,1,1,1,1]}}]}");

  private static final double RELIEF = 0.6;
  private static final double HANDLE = 0.75;

  static Stream<Arguments> shipped() throws IOException {
    final List<Arguments> cases = new ArrayList<>();
    try (Stream<Path> recipes = Files.list(Path.of("recipes"))) {
      for (final Path recipe : recipes.sorted().toList()) {
        for (final LeafSize size : LeafSize.all()) {
          cases.add(Arguments.of(recipe.getFileName().toString(), size));
        }
      }
    }
    return cases.stream();
  }

  @ParameterizedTest
  @MethodSource("shipped")
  void everyShippedRecipeStaysInsideItsLeafAtEverySize(final String recipe, final LeafSize size) {
    final List<Map<String, Object>> cubes =
        LeafComposer.compose(JsonReader.object(Path.of("recipes", recipe)), size);
    assertTrue(cubes.size() > 1, "a leaf is more than a slab");
    for (final Map<String, Object> cube : cubes) {
      final String name = recipe + " " + size.id() + " " + cube;
      assertTrue(PartCubes.from(cube, 0) >= -RELIEF - HANDLE - 1e-9, name);
      assertTrue(PartCubes.to(cube, 0) <= Cubes.BACK + RELIEF + HANDLE + 1e-9, name);
      if (cube.containsKey("rotation")) {
        final double reach = (PartCubes.to(cube, 1) - PartCubes.from(cube, 1)) / Math.sqrt(2);
        final double up = (PartCubes.to(cube, 1) + PartCubes.from(cube, 1)) / 2;
        final double along = (PartCubes.to(cube, 2) + PartCubes.from(cube, 2)) / 2;
        assertTrue(reach <= 16, name);
        assertTrue(up - reach >= 0 && up + reach <= size.high(), name);
        assertTrue(along - reach >= 0 && along + reach <= size.wide(), name);
        continue;
      }
      assertTrue(PartCubes.from(cube, 1) >= 0 && PartCubes.to(cube, 1) <= size.high(), name);
      assertTrue(PartCubes.from(cube, 2) >= 0 && PartCubes.to(cube, 2) <= size.wide(), name);
      assertTrue(PartCubes.to(cube, 1) > PartCubes.from(cube, 1), name);
      assertTrue(PartCubes.to(cube, 2) > PartCubes.from(cube, 2), name);
    }
  }

  @Test
  void addsEveryPartInOrder() {
    final List<Map<String, Object>> cubes = LeafComposer.compose(RECIPE, new LeafSize(2, 2));
    assertEquals(
        List.of("s", "f", "f", "f", "f", "c"), cubes.stream().map(c -> c.get("name")).toList());
  }

  @Test
  void leavesOutAPartThatIsNotForThisSize() {
    assertEquals(5, LeafComposer.compose(RECIPE, new LeafSize(1, 2)).size());
  }

  @Test
  void aRecipeWithNoPartsIsEmpty() {
    assertEquals(List.of(), LeafComposer.compose(Map.of(), new LeafSize(1, 2)));
  }
}
