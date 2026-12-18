package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import com.grahambartley.heistcraft.tools.doormodel.materials.DoorMaterials;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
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
    final Map<String, Object> read = JsonReader.object(Path.of("recipes", recipe));
    final List<Map<String, Object>> cubes = LeafComposer.compose(read, size);
    final boolean hung = LeafComposer.front(read) == Cubes.FRONT;
    final double inside = hung ? -RELIEF - HANDLE : 0;
    final double outside = hung ? Cubes.BACK + RELIEF + HANDLE : LeafSize.CELL + RELIEF;
    assertTrue(cubes.size() > 1, "a leaf is more than a slab");
    for (final Map<String, Object> cube : cubes) {
      final String name = recipe + " " + size.id() + " " + cube;
      assertTrue(PartCubes.from(cube, 0) >= inside - 1e-9, name);
      assertTrue(PartCubes.to(cube, 0) <= outside + 1e-9, name);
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

  @ParameterizedTest
  @MethodSource("shipped")
  void nothingSitsBehindAnyPaneSoGlassStaysSeeThrough(final String recipe, final LeafSize size) {
    final List<Map<String, Object>> cubes =
        LeafComposer.compose(JsonReader.object(Path.of("recipes", recipe)), size);
    for (final Map<String, Object> pane : PartCubes.named(cubes, DoorMaterials.GLASS)) {
      final double area = overlap(pane, pane);
      double covered = 0;
      for (final Map<String, Object> cube : cubes) {
        final String name = String.valueOf(cube.get("name"));
        if (cube == pane
            || name.equals(DoorMaterials.GLASS)
            || name.equals(DoorMaterials.GLINT_LONG)
            || name.equals(DoorMaterials.GLINT_SHORT)) {
          continue;
        }
        final double over = overlap(pane, cube);
        if (over <= 0) {
          continue;
        }
        final boolean through =
            PartCubes.from(cube, 0) <= PartCubes.from(pane, 0)
                && PartCubes.to(cube, 0) >= PartCubes.to(pane, 0);
        assertTrue(through, recipe + " " + size.id() + " has " + cube + " behind " + pane);
        covered += over;
      }
      assertTrue(covered < area / 2, recipe + " " + size.id() + " hides its glass " + pane);
    }
  }

  @Test
  void carvesEveryHoleOutOfTheSlabAndDrawsNoHole() {
    final List<Map<String, Object>> cubes =
        LeafComposer.compose(
            Recipes.of(
                "{'layout':{'stile':2,'topRail':2,'bottomRail':2},'parts':["
                    + "{'part':'slab','material':'s','within':'frame'},"
                    + "{'part':'porthole','material':'r','size':10,'rim':2,'y':20}]}"),
            new LeafSize(1, 2));
    assertTrue(cubes.stream().noneMatch(cube -> Carving.HOLE.equals(cube.get("name"))));
    final Map<String, Object> hollow =
        Cubes.cube("h", new Span(Cubes.FRONT, Cubes.BACK), new Span(18, 22), new Span(6, 10));
    for (final Map<String, Object> slab : PartCubes.named(cubes, "s")) {
      assertEquals(0, overlap(hollow, slab), "no slab is left in the glass: " + slab);
    }
  }

  private static double overlap(final Map<String, Object> a, final Map<String, Object> b) {
    final double up =
        Math.min(PartCubes.to(a, 1), PartCubes.to(b, 1))
            - Math.max(PartCubes.from(a, 1), PartCubes.from(b, 1));
    final double along =
        Math.min(PartCubes.to(a, 2), PartCubes.to(b, 2))
            - Math.max(PartCubes.from(a, 2), PartCubes.from(b, 2));
    return up > 0 && along > 0 ? up * along : 0;
  }

  @Test
  void aFlapCutAddsTheFlapPartsAtTheColumnAsked() {
    final Map<String, Object> recipe =
        Recipes.of(
            "{'layout':{'stile':2,'topRail':2,'bottomRail':2},'parts':["
                + "{'part':'slab','material':'s'}],"
                + "'flap':[{'part':'flap','material':'f'}]}");
    assertTrue(LeafComposer.hasFlap(recipe));
    assertEquals(List.of(), PartCubes.named(LeafComposer.compose(recipe, new LeafSize(3, 2)), "f"));
    final List<Map<String, Object>> lining =
        PartCubes.named(LeafComposer.flapped(recipe, new LeafSize(3, 2), 2), "f");
    assertEquals(3, lining.size());
    assertEquals(35.0, PartCubes.from(lining.get(0), 2));
  }

  @Test
  void aFrontMovesTheWholeLeafAcrossTheCell() {
    final Map<String, Object> moved = new LinkedHashMap<>(RECIPE);
    moved.put(LeafComposer.FRONT, 6.5);
    final List<Map<String, Object>> plain = LeafComposer.compose(RECIPE, new LeafSize(2, 2));
    final List<Map<String, Object>> across = LeafComposer.compose(moved, new LeafSize(2, 2));
    assertEquals(plain.size(), across.size());
    for (int i = 0; i < plain.size(); i++) {
      assertEquals(PartCubes.from(plain.get(i), 0) + 6.5, PartCubes.from(across.get(i), 0), 1e-9);
      assertEquals(PartCubes.to(plain.get(i), 0) + 6.5, PartCubes.to(across.get(i), 0), 1e-9);
      assertEquals(PartCubes.from(plain.get(i), 1), PartCubes.from(across.get(i), 1));
      assertEquals(PartCubes.to(plain.get(i), 2), PartCubes.to(across.get(i), 2));
    }
  }

  @Test
  void refusesAFrontThatIsNotOneNumber() {
    assertThrows(
        IllegalArgumentException.class,
        () -> LeafComposer.front(Recipes.of("{'front':{'by':'width','values':[1,2,3,4,5]}}")));
  }

  @Test
  void aLeafIsHingedUnlessItsRecipeSaysNot() {
    assertEquals(true, LeafComposer.hinged(RECIPE));
    assertEquals(false, LeafComposer.hinged(Recipes.of("{'hinged':false}")));
    assertThrows(
        IllegalArgumentException.class, () -> LeafComposer.hinged(Recipes.of("{'hinged':'no'}")));
    assertThrows(
        IllegalArgumentException.class,
        () -> LeafComposer.hinged(Recipes.of("{'hinged':false,'dyes':{'from':'a','to':'b'}}")));
  }

  @Test
  void aRecipeWithNoFlapListHasNone() {
    assertEquals(false, LeafComposer.hasFlap(RECIPE));
  }
}
