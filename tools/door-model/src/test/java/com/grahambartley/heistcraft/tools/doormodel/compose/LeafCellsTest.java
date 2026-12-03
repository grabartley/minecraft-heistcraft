package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.grahambartley.heistcraft.tools.doormodel.preview.Docs;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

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
    final LeafCells.Piece piece = LeafCells.piece(cubes, SIZE, 1, 1, "minecraft:block/oak_planks");
    final Map<String, Object> element = only(piece.left());
    assertEquals(Recipes.of("{'p':[0,0,0]}").get("p"), element.get("from"));
    assertEquals(Recipes.of("{'p':[3,16,16]}").get("p"), element.get("to"));
    assertEquals(
        List.of("south", "east", "west", "up"),
        List.copyOf(Docs.map(element.get("faces")).keySet()));
    assertEquals(
        "minecraft:block/oak_planks", Docs.map(piece.left().get("textures")).get("particle"));
  }

  @Test
  void theRightHingeIsTheMirrorOfTheLeft() {
    final List<Map<String, Object>> cubes =
        List.of(Cubes.cube(PLANKS, new Span(0, 3), new Span(0, 8), new Span(0, 4)));
    final LeafCells.Piece piece = LeafCells.piece(cubes, SIZE, 0, 0, "p");
    assertEquals(Recipes.of("{'p':[0,0,12]}").get("p"), only(piece.right()).get("from"));
    assertEquals(Recipes.of("{'p':[3,8,16]}").get("p"), only(piece.right()).get("to"));
    assertNotEquals(piece.left(), piece.right());
  }

  @Test
  void aProudCubeIsPulledInOffTheOuterEdgeOnly() {
    final List<Map<String, Object>> cubes =
        List.of(Cubes.through(PLANKS, 0.3, new Span(0, 32), new Span(0, 32)));
    final Map<String, Object> corner = only(LeafCells.piece(cubes, SIZE, 0, 0, "p").left());
    assertEquals(Recipes.of("{'p':[-0.3,0.04,0.04]}").get("p"), corner.get("from"));
    assertEquals(Recipes.of("{'p':[3.3,16,16]}").get("p"), corner.get("to"));
  }

  @Test
  void aTurnedCubeBelongsToOneCellEvenOnASeam() {
    final Map<String, Object> crest =
        Cubes.turned(Cubes.through(PLANKS, 0.3, new Span(14, 18), new Span(14, 18)), 45);
    int owners = 0;
    for (int column = 0; column < 2; column++) {
      for (int row = 0; row < 2; row++) {
        owners += LeafCells.owned(List.of(crest), SIZE, column, row).size();
      }
    }
    assertEquals(1, owners);
    assertEquals(1, elements(LeafCells.piece(List.of(crest), SIZE, 1, 1, "p").left()).size());
    assertEquals(0, elements(LeafCells.piece(List.of(crest), SIZE, 0, 0, "p").left()).size());
  }
}
