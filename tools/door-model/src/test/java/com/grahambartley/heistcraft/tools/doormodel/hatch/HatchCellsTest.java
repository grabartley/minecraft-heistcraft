package com.grahambartley.heistcraft.tools.doormodel.hatch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import com.grahambartley.heistcraft.tools.doormodel.slice.Slots;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HatchCellsTest {

  private static final String ALL = "[\"down\",\"east\",\"north\",\"south\",\"up\",\"west\"]";
  private static final String SLAB = "[0,0,0],[16,3,16]";

  @SuppressWarnings("unchecked")
  private static List<Object> summary(final List<Map<String, Object>> elements) {
    return elements.stream()
        .map(
            e ->
                (Object)
                    List.of(
                        e.get("from"),
                        e.get("to"),
                        List.copyOf(new TreeSet<>(((Map<String, Object>) e.get("faces")).keySet())),
                        e.containsKey("rotation")))
        .toList();
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "first | first | [["
            + SLAB
            + ",[\"down\",\"north\",\"up\",\"west\"],false],"
            + "[[6,3,6],[10,4,10],"
            + ALL
            + ",true]]",
        "first | inner | [[" + SLAB + ",[\"down\",\"up\",\"west\"],false]]",
        "first | last | [[" + SLAB + ",[\"down\",\"south\",\"up\",\"west\"],false]]",
        "first | only | [[[10,0,-4],[16,1,6],[\"down\",\"north\",\"south\",\"up\",\"west\"],false]]",
        "inner | first | [["
            + SLAB
            + ",[\"down\",\"north\",\"up\"],false],"
            + "[[4,3,4],[12,5,12],"
            + ALL
            + ",false]]",
        "inner | inner | [[" + SLAB + ",[\"down\",\"up\"],false]]",
        "inner | last | [[" + SLAB + ",[\"down\",\"south\",\"up\"],false]]",
        "inner | only | [[[0,0,-4],[4,1,6],[\"down\",\"east\",\"north\",\"south\",\"up\"],false]]",
        "last | first | [[" + SLAB + ",[\"down\",\"east\",\"north\",\"up\"],false]]",
        "last | inner | [[" + SLAB + ",[\"down\",\"east\",\"up\"],false]]",
        "last | last | [[" + SLAB + ",[\"down\",\"east\",\"south\",\"up\"],false]]",
        "last | only | []",
        "only | first | []",
        "only | inner | []",
        "only | last | []",
        "only | only | [[" + SLAB + "," + ALL + ",false]]"
      })
  void slicesEachCellLikeThePythonSlicer(final String col, final String row, final String json) {
    final List<Map<String, Object>> elements =
        HatchCells.cell(HatchFixture.project(HatchFixture.ALL), col, row, new Slots());
    assertEquals(JsonReader.parse(json), summary(elements));
  }

  @Test
  void namesTheTexturesItUses() {
    final Slots slots = new Slots();
    HatchCells.cell(HatchFixture.project(HatchFixture.ALL), "inner", "inner", slots);
    assertEquals(Map.of("oak", "t0"), slots.byTexture());
  }

  @Test
  void leavesSlotsEmptyForAnEmptyCell() {
    final Slots slots = new Slots();
    assertTrue(
        HatchCells.cell(HatchFixture.project(HatchFixture.ALL), "only", "first", slots).isEmpty());
    assertTrue(slots.byTexture().isEmpty());
  }

  @Test
  void keepsARotatedCubeOnlyInTheCellHoldingItsOrigin() {
    final List<String> cubes =
        List.of(
            HatchFixture.cube(
                "lean", "[10,0,0]", "[20,2,4]", ",\"rotation\":[0,0,22.5],\"origin\":[16,0,2]"));
    assertEquals(
        List.of(), HatchCells.cell(HatchFixture.project(cubes), "first", "first", new Slots()));
    final List<Map<String, Object>> inner =
        HatchCells.cell(HatchFixture.project(cubes), "inner", "first", new Slots());
    assertEquals(JsonReader.parse("[[[-6,0,0],[4,2,4]," + ALL + ",true]]"), summary(inner));
    assertEquals(
        JsonReader.parse("{\"origin\":[0,0,2],\"axis\":\"z\",\"angle\":22.5,\"rescale\":false}"),
        inner.get(0).get("rotation"));
  }

  @Test
  void doesNotChangeTheProjectCubes() {
    final var project = HatchFixture.project(HatchFixture.ALL);
    HatchCells.cell(project, "inner", "inner", new Slots());
    assertEquals(List.of(0L, 0L, 0L), project.elements().get(0).get("from"));
    assertEquals(List.of(48L, 3L, 48L), project.elements().get(0).get("to"));
  }

  @Test
  void usesTheDoorColumnsAsCellOffsets() {
    assertEquals(
        JsonReader.parse("{\"first\":0,\"inner\":16,\"last\":32,\"only\":64}"), HatchCells.CELLS);
    assertEquals(List.of("first", "inner", "last", "only"), List.copyOf(HatchCells.CELLS.keySet()));
  }

  @Test
  void rejectsAnUnknownCell() {
    assertThrows(
        NullPointerException.class,
        () ->
            HatchCells.cell(
                HatchFixture.project(HatchFixture.ALL), "middle", "first", new Slots()));
  }
}
