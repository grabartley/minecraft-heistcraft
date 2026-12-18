package com.grahambartley.heistcraft.tools.doormodel.slice;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class CellSlicerTest {

  private static Object json(final String text) {
    return JsonReader.parse(text);
  }

  @Test
  @SuppressWarnings("unchecked")
  void cutsAnyCellOfAnyGridAndKeepsOnlyTheFacesACubeAsksFor() {
    final String cubes =
        """
        [{"name":"@v:block/oak_planks","from":[0,0,0],"to":[3,80,80],"keep":["west","east"]}]""";
    assertEquals(
        json(
            """
            [{"from":[0,0,0],"to":[3,16,16],"faces":{
              "east":{"uv":[0,0,16,16],"texture":"#t0"},
              "west":{"uv":[0,0,16,16],"texture":"#t0"}}}]"""),
        CellSlicer.cut(
            (List<Map<String, Object>>) json(cubes),
            2,
            1,
            new CellSlicer.Cell(64, 48, false, true, false, false),
            new Slots()));
  }

  @SuppressWarnings("unchecked")
  private static List<Map<String, Object>> cutInto(final String cubes, final long column) {
    return CellSlicer.cut(
        (List<Map<String, Object>>) json(cubes),
        2,
        1,
        new CellSlicer.Cell(column, 0, column == 0, column == 16, true, true),
        new Slots());
  }

  @Test
  void dropsTheFacesACubeLosesAtTheSeamItIsCutAt() {
    final List<Map<String, Object>> first =
        cutInto("[{\"name\":\"@v:block/oak_planks\",\"from\":[0,0,0],\"to\":[3,16,32]}]", 0);
    assertEquals(1, first.size());
    @SuppressWarnings("unchecked")
    final Map<String, Object> faces = (Map<String, Object>) first.get(0).get("faces");
    assertEquals(false, faces.containsKey("south"));
    assertEquals(true, faces.containsKey("north"));
  }

  @Test
  void keepsATurnedCubeWholeInTheCellThatHoldsItsOrigin() {
    final String turned =
        "[{\"name\":\"@v:block/oak_planks\",\"from\":[0,4,12],\"to\":[3,8,20],"
            + "\"origin\":[1,6,18],\"rotation\":[22.5,0,0]}]";
    assertEquals(List.of(), cutInto(turned, 0));
    final List<Map<String, Object>> second = cutInto(turned, 16);
    assertEquals(1, second.size());
    assertEquals(json("[0,4,-4]"), second.get(0).get("from"));
    assertEquals(json("[3,8,4]"), second.get(0).get("to"));
  }

  static Stream<Arguments> rotations() {
    return Stream.of(
        Arguments.of("{}", false),
        Arguments.of("{\"rotation\":null}", false),
        Arguments.of("{\"rotation\":[]}", false),
        Arguments.of("{\"rotation\":[0,0,0]}", false),
        Arguments.of("{\"rotation\":[0,0.0,0]}", false),
        Arguments.of("{\"rotation\":[0,22.5,0]}", true),
        Arguments.of("{\"rotation\":[-45,0,0]}", true));
  }

  @ParameterizedTest
  @MethodSource("rotations")
  @SuppressWarnings("unchecked")
  void treatsACubeAsRotatedOnlyWhenOneAngleIsNonZero(final String cube, final boolean rotated) {
    assertEquals(rotated, CellSlicer.rotated((Map<String, Object>) json(cube)));
  }

  static Stream<Arguments> cuts() {
    return Stream.of(
        Arguments.of(-2L, 20L, false, false, List.of(0L, 16L)),
        Arguments.of(-2L, 20L, true, false, List.of(-2L, 16L)),
        Arguments.of(-2L, 20L, false, true, List.of(0L, 20L)),
        Arguments.of(-2L, 20L, true, true, List.of(-2L, 20L)),
        Arguments.of(4L, 12L, false, false, List.of(4L, 12L)),
        Arguments.of(2.5, 13.5, false, false, List.of(2.5, 13.5)),
        Arguments.of(20L, 24L, false, false, List.of(20L, 16L)));
  }

  @ParameterizedTest
  @MethodSource("cuts")
  void clampsASpanToTheCellUnlessThatSideIsAnOuterEdge(
      final Object lo,
      final Object hi,
      final boolean outerLo,
      final boolean outerHi,
      final List<Object> expected) {
    assertArrayEquals(expected.toArray(), CellSlicer.cut(lo, hi, 0L, 16L, outerLo, outerHi));
  }

  @ParameterizedTest
  @MethodSource("joins")
  void joinsWholeCubesThatMeetFaceToFaceInsideTheCell(final String cubes, final int elements) {
    assertEquals(elements, cutInto(cubes, 0).size());
  }

  static Stream<Arguments> joins() {
    final String oak = "\"name\":\"@v:block/oak_planks\"";
    return Stream.of(
        Arguments.of(
            "[{"
                + oak
                + ",\"from\":[0,0,0],\"to\":[3,8,16]},"
                + "{"
                + oak
                + ",\"from\":[0,8,0],\"to\":[3,16,16]}]",
            1),
        Arguments.of(
            "[{"
                + oak
                + ",\"from\":[0,0,0],\"to\":[3,16,8]},"
                + "{"
                + oak
                + ",\"from\":[0,0,8],\"to\":[3,16,16]}]",
            1),
        Arguments.of(
            "[{\"name\":\"@iron.bevel\",\"from\":[0,0,0],\"to\":[3,8,16]},"
                + "{\"name\":\"@iron.bevel\",\"from\":[0,8,0],\"to\":[3,16,16]}]",
            2),
        Arguments.of(
            "[{"
                + oak
                + ",\"from\":[0,0,0],\"to\":[3,8,16],\"keep\":[\"west\",\"east\"]},"
                + "{"
                + oak
                + ",\"from\":[0,8,0],\"to\":[3,16,16]}]",
            2),
        Arguments.of(
            "[{"
                + oak
                + ",\"from\":[0,0,0],\"to\":[3,8,16]},"
                + "{"
                + oak
                + ",\"from\":[0,8,0],\"to\":[3,16,12]}]",
            2),
        Arguments.of(
            "[{"
                + oak
                + ",\"from\":[0,0,-4],\"to\":[3,16,8]},"
                + "{"
                + oak
                + ",\"from\":[0,0,8],\"to\":[3,16,16]}]",
            2),
        Arguments.of(
            "[{"
                + oak
                + ",\"from\":[0,0,0],\"to\":[3,8,16]},"
                + "{\"name\":\"@v:block/spruce_planks\",\"from\":[0,8,0],\"to\":[3,16,16]}]",
            2));
  }

  @Test
  @SuppressWarnings("unchecked")
  void aJoinedCubeKeepsTheOuterFacesOfBothPieces() {
    final List<Map<String, Object>> joined =
        cutInto(
            "[{\"name\":\"@v:block/oak_planks\",\"from\":[0,0,0],\"to\":[3,8,16]},"
                + "{\"name\":\"@v:block/oak_planks\",\"from\":[0,8,0],\"to\":[3,16,16]}]",
            0);
    assertEquals(List.of(0L, 0L, 0L), joined.get(0).get("from"));
    assertEquals(List.of(3L, 16L, 16L), joined.get(0).get("to"));
    final Map<String, Object> faces = (Map<String, Object>) joined.get(0).get("faces");
    assertEquals(true, faces.containsKey("up"));
    assertEquals(true, faces.containsKey("down"));
  }
}
