package com.grahambartley.heistcraft.tools.doormodel.slice;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class CellSlicerTest {

  private static final String FIXTURE =
      """
      {"textures":[{"name":"block/oak.png"}],"elements":[
      {"name":"stile","from":[0,0,0],"to":[3,40,20],"faces":{
        "north":{"uv":[0,0,3,16],"texture":0},"south":{"uv":[0,0,3,16],"texture":0},
        "east":{"uv":[0,0,16,16],"texture":0},"west":{"uv":[0,0,16,16],"texture":0},
        "up":{"uv":[0,0,3,16],"texture":0},"down":{"uv":[0,0,3,16],"texture":0}}},
      {"name":"pin","from":[1,18,6],"to":[2,22,10],"origin":[1.5,20,8],"rotation":[0,22.5,0],
        "faces":{"north":{"uv":[0,0,4,4],"texture":0}}},
      {"name":"ghost","from":[0,0,0],"to":[3,16,16],"visibility":false,
        "faces":{"north":{"uv":[0,0,4,4],"texture":0}}},
      {"name":"mesh","type":"mesh","from":[0,0,0],"to":[3,16,16],
        "faces":{"north":{"uv":[0,0,4,4],"texture":0}}},
      {"name":"only","from":[0,0,60],"to":[3,48,64],"faces":{
        "north":{"uv":[0,0,3,16],"texture":0},"up":{"uv":[0,0,3,4],"texture":0}}},
      {"name":"sheet","from":[0,4,16],"to":[3,12,16],"faces":{"west":{"uv":[0,0,8,8],"texture":0}}}
      ]}""";

  private static Object json(final String text) {
    return JsonReader.parse(text);
  }

  @SuppressWarnings("unchecked")
  private static Project project(final String text) {
    return Project.of((Map<String, Object>) json(text));
  }

  static Stream<Arguments> cells() {
    return Stream.of(
        Arguments.of(
            "z",
            "bottom",
            "first",
            """
            [{"from":[0,0,0],"to":[3,16,16],"faces":{
              "north":{"uv":[0,9.6,3,16],"texture":"#t0"},
              "east":{"uv":[3.2,9.6,16,16],"texture":"#t0"},
              "west":{"uv":[0,9.6,12.8,16],"texture":"#t0"},
              "down":{"uv":[0,0,3,12.8],"texture":"#t0"}}},
             {"from":[0,4,16],"to":[3,12,16],"faces":{"west":{"uv":[0,0,8,8],"texture":"#t0"}}}]"""),
        Arguments.of(
            "z",
            "bottom",
            "inner",
            """
            [{"from":[0,0,0],"to":[3,16,4],"faces":{
              "south":{"uv":[0,9.6,3,16],"texture":"#t0"},
              "east":{"uv":[0,9.6,3.2,16],"texture":"#t0"},
              "west":{"uv":[12.8,9.6,16,16],"texture":"#t0"},
              "down":{"uv":[0,12.8,3,16],"texture":"#t0"}}},
             {"from":[0,4,0],"to":[3,12,0],"faces":{"west":{"uv":[0,0,8,8],"texture":"#t0"}}}]"""),
        Arguments.of(
            "z",
            "middle",
            "first",
            """
            [{"from":[0,0,0],"to":[3,16,16],"faces":{
              "north":{"uv":[0,3.2,3,9.6],"texture":"#t0"},
              "east":{"uv":[3.2,3.2,16,9.6],"texture":"#t0"},
              "west":{"uv":[0,3.2,12.8,9.6],"texture":"#t0"}}},
             {"from":[1,2,6],"to":[2,6,10],"faces":{"north":{"uv":[0,0,4,4],"texture":"#t0"}},
              "rotation":{"origin":[1.5,4,8],"axis":"y","angle":22.5,"rescale":false}}]"""),
        Arguments.of(
            "z",
            "middle",
            "inner",
            """
            [{"from":[0,0,0],"to":[3,16,4],"faces":{
              "south":{"uv":[0,3.2,3,9.6],"texture":"#t0"},
              "east":{"uv":[0,3.2,3.2,9.6],"texture":"#t0"},
              "west":{"uv":[12.8,3.2,16,9.6],"texture":"#t0"}}}]"""),
        Arguments.of(
            "z",
            "top",
            "inner",
            """
            [{"from":[0,0,0],"to":[3,8,4],"faces":{
              "south":{"uv":[0,0,3,3.2],"texture":"#t0"},
              "east":{"uv":[0,0,3.2,3.2],"texture":"#t0"},
              "west":{"uv":[12.8,0,16,3.2],"texture":"#t0"},
              "up":{"uv":[0,12.8,3,16],"texture":"#t0"}}}]"""),
        Arguments.of("z", "top", "last", "[]"),
        Arguments.of(
            "z",
            "bottom",
            "only",
            """
            [{"from":[0,0,-4],"to":[3,16,0],"faces":{
              "north":{"uv":[0,10.6667,3,16],"texture":"#t0"}}}]"""),
        Arguments.of(
            "z",
            "top",
            "only",
            """
            [{"from":[0,0,-4],"to":[3,16,0],"faces":{
              "north":{"uv":[0,0,3,5.3333],"texture":"#t0"},
              "up":{"uv":[0,0,3,4],"texture":"#t0"}}}]"""),
        Arguments.of(
            "x",
            "middle",
            "first",
            """
            [{"from":[0,0,0],"to":[3,16,20],"faces":{
              "north":{"uv":[0,3.2,3,9.6],"texture":"#t0"},
              "south":{"uv":[0,3.2,3,9.6],"texture":"#t0"},
              "east":{"uv":[0,3.2,16,9.6],"texture":"#t0"},
              "west":{"uv":[0,3.2,16,9.6],"texture":"#t0"}}},
             {"from":[1,2,6],"to":[2,6,10],"faces":{"north":{"uv":[0,0,4,4],"texture":"#t0"}},
              "rotation":{"origin":[1.5,4,8],"axis":"y","angle":22.5,"rescale":false}},
             {"from":[0,0,60],"to":[3,16,64],"faces":{
              "north":{"uv":[0,5.3333,3,10.6667],"texture":"#t0"}}}]"""));
  }

  @ParameterizedTest
  @MethodSource("cells")
  void slicesTheProjectIntoOneCellAsThePythonSlicerDid(
      final String along, final String seg, final String col, final String expected) {
    final Slots slots = new Slots();
    assertEquals(json(expected), CellSlicer.cell(project(FIXTURE), seg, col, along, slots));
  }

  @Test
  void slotsOnlyTheTexturesTheCellUses() {
    final Slots empty = new Slots();
    CellSlicer.cell(project(FIXTURE), "top", "last", "z", empty);
    assertEquals(Map.of(), empty.byTexture());
    final Slots used = new Slots();
    CellSlicer.cell(project(FIXTURE), "bottom", "first", "z", used);
    assertEquals(Map.of("block/oak", "t0"), used.byTexture());
  }

  @Test
  void leavesTheProjectCubesUntouched() {
    final Project project = project(FIXTURE);
    final Object before = json(FIXTURE);
    CellSlicer.cell(project, "middle", "inner", "z", new Slots());
    assertEquals(before, project.data());
  }

  @Test
  void keepsARotatedFaceOnACubeThatFitsInsideOneCell() {
    final String text =
        """
        {"textures":[{"name":"block/oak"}],"elements":[{"name":"knob","from":[0,0,0],
          "to":[3,10,4],"faces":{"north":{"uv":[0,0,3,10],"texture":0,"rotation":90}}}]}""";
    assertEquals(
        json(
            """
            [{"from":[0,0,0],"to":[3,10,4],"faces":{
              "north":{"uv":[0,0,3,10],"texture":"#t0","rotation":90}}}]"""),
        CellSlicer.cell(project(text), "bottom", "first", "z", new Slots()));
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
            List.of(),
            2,
            1,
            new CellSlicer.Cell(64, 48, false, true, false, false),
            new Slots()));
  }

  @Test
  void refusesToCutACubeWithRotatedFacesAtASeam() {
    final String text =
        """
        {"textures":[{"name":"block/oak"}],"elements":[{"name":"knob","from":[0,0,0],
          "to":[3,20,4],"faces":{"north":{"uv":[0,0,3,10],"texture":0,"rotation":90}}}]}""";
    final IllegalStateException e =
        assertThrows(
            IllegalStateException.class,
            () -> CellSlicer.cell(project(text), "bottom", "first", "z", new Slots()));
    assertEquals("cube knob has rotated faces and is cut at a seam", e.getMessage());
  }

  @Test
  void failsOnAnUnknownColumnOrAxis() {
    assertThrows(
        NullPointerException.class,
        () -> CellSlicer.cell(project(FIXTURE), "bottom", "outer", "z", new Slots()));
    assertThrows(
        IllegalArgumentException.class,
        () -> CellSlicer.cell(project(FIXTURE), "bottom", "first", "w", new Slots()));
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
}
