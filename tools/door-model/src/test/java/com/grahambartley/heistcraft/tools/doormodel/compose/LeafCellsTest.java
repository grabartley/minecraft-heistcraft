package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.doormodel.preview.Docs;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LeafCellsTest {

  private static final LeafSize SIZE = new LeafSize(2, 2);
  private static final String PLANKS = "@v:block/oak_planks";

  private static List<Object> elements(final Map<String, Object> model) {
    return Docs.list(model.get("elements"));
  }

  private static Map<String, Object> only(final Map<String, Object> model) {
    assertEquals(1, elements(model).size());
    return Docs.map(elements(model).get(0));
  }

  @Test
  void cutsAWholeLeafCubeDownToTheCell() {
    final List<Map<String, Object>> cubes =
        List.of(Cubes.cube(PLANKS, new Span(0, 3), new Span(0, 32), new Span(0, 32)));
    final LeafCells.Piece piece =
        LeafCells.piece(
            cubes,
            LeafFrame.STANDING,
            0,
            SIZE.width(),
            SIZE.height(),
            1,
            1,
            "minecraft:block/oak_planks",
            true);
    final Map<String, Object> element = only(piece.left());
    assertEquals(Recipes.of("{'p':[0,0,0]}").get("p"), element.get("from"));
    assertEquals(Recipes.of("{'p':[3,16,16]}").get("p"), element.get("to"));
    assertEquals(
        List.of("south", "east", "west", "up"),
        List.copyOf(Docs.map(element.get("faces")).keySet()));
    assertEquals(
        "minecraft:block/oak_planks", Docs.map(piece.left().get("textures")).get("particle"));
  }

  @ParameterizedTest
  @CsvSource({"0, 0, 0.04, 0.04, 16, 16", "1, 0, 0, 0.04, 15.96, 16", "0, 1, 0.04, 0, 16, 15.96"})
  void everyOuterEdgeOfTheLeafPullsAProudCubeIn(
      final int column,
      final int row,
      final double fromAlong,
      final double fromUp,
      final double toAlong,
      final double toUp) {
    final List<Map<String, Object>> cubes =
        List.of(Cubes.through(PLANKS, 0.3, new Span(0, 32), new Span(0, 32)));
    final Map<String, Object> cell =
        only(
            LeafCells.piece(
                    cubes,
                    LeafFrame.STANDING,
                    0,
                    SIZE.width(),
                    SIZE.height(),
                    column,
                    row,
                    "p",
                    true)
                .left());
    assertEquals(fromAlong, PartCubes.from(cell, 2));
    assertEquals(fromUp, PartCubes.from(cell, 1));
    assertEquals(toAlong, PartCubes.to(cell, 2));
    assertEquals(toUp, PartCubes.to(cell, 1));
  }

  @Test
  void theRightHingeIsTheMirrorOfTheLeft() {
    final List<Map<String, Object>> cubes =
        List.of(Cubes.cube(PLANKS, new Span(0, 3), new Span(0, 8), new Span(0, 4)));
    final LeafCells.Piece piece =
        LeafCells.piece(cubes, LeafFrame.STANDING, 0, SIZE.width(), SIZE.height(), 0, 0, "p", true);
    assertEquals(
        Recipes.of("{'p':[0,0,12]}").get("p"), only(piece.right().orElseThrow()).get("from"));
    assertEquals(
        Recipes.of("{'p':[3,8,16]}").get("p"), only(piece.right().orElseThrow()).get("to"));
    assertNotEquals(piece.left(), piece.right().orElseThrow());
  }

  @Test
  void aProudCubeIsPulledInOffTheOuterEdgeOnly() {
    final List<Map<String, Object>> cubes =
        List.of(Cubes.through(PLANKS, 0.3, new Span(0, 32), new Span(0, 32)));
    final Map<String, Object> corner =
        only(
            LeafCells.piece(
                    cubes, LeafFrame.STANDING, 0, SIZE.width(), SIZE.height(), 0, 0, "p", true)
                .left());
    assertEquals(Recipes.of("{'p':[-0.3,0.04,0.04]}").get("p"), corner.get("from"));
    assertEquals(Recipes.of("{'p':[3.3,16,16]}").get("p"), corner.get("to"));
  }

  @Test
  void aFlatLeafPullsInWhatStandsProudOfItsUnderside() {
    final Map<String, Object> laid =
        LeafFrame.FLAT.lay(
            Cubes.across(Cubes.through(PLANKS, 0.3, new Span(0, 32), new Span(0, 32)), 13));
    final LeafCells.Piece piece =
        LeafCells.piece(
            List.of(laid), LeafFrame.FLAT, 13, SIZE.width(), SIZE.height(), 0, 0, "p", false);
    final Map<String, Object> corner = only(piece.left());
    assertEquals(0.04, PartCubes.from(corner, 0), 1e-9);
    assertEquals(12.7, PartCubes.from(corner, 1), 1e-9);
    assertEquals(0.04, PartCubes.from(corner, 2), 1e-9);
    assertEquals(16.3, PartCubes.to(corner, 1), 1e-9);
    assertTrue(piece.right().isEmpty(), "a flat leaf has one hinge");
  }

  @Test
  void aTurnedCubeBelongsToOneCellEvenOnASeam() {
    final Map<String, Object> crest =
        Cubes.turned(Cubes.through(PLANKS, 0.3, new Span(14, 18), new Span(14, 18)), 45);
    int owners = 0;
    for (int column = 0; column < 2; column++) {
      for (int row = 0; row < 2; row++) {
        owners +=
            LeafCells.owned(
                    List.of(crest), LeafFrame.STANDING, SIZE.width(), SIZE.height(), column, row)
                .size();
      }
    }
    assertEquals(1, owners);
    assertEquals(
        1,
        elements(
                LeafCells.piece(
                        List.of(crest),
                        LeafFrame.STANDING,
                        0,
                        SIZE.width(),
                        SIZE.height(),
                        1,
                        1,
                        "p",
                        true)
                    .left())
            .size());
    assertEquals(
        0,
        elements(
                LeafCells.piece(
                        List.of(crest),
                        LeafFrame.STANDING,
                        0,
                        SIZE.width(),
                        SIZE.height(),
                        0,
                        0,
                        "p",
                        true)
                    .left())
            .size());
  }
}
