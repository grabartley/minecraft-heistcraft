package com.grahambartley.heistcraft.tools.doormodel.edges;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class EdgeStaggerTest {

  private static final EdgeStagger.Edge NORTH = EdgeStagger.Edge.slicedCell(2, false);
  private static final EdgeStagger.Edge SOUTH = EdgeStagger.Edge.slicedCell(2, true);
  private static final EdgeStagger.Edge DOWN = EdgeStagger.Edge.slicedCell(1, false);
  private static final EdgeStagger.Edge UP = EdgeStagger.Edge.slicedCell(1, true);

  @SuppressWarnings("unchecked")
  private static List<Map<String, Object>> elements(final String json) {
    return (List<Map<String, Object>>) JsonReader.parse(json);
  }

  @SuppressWarnings("unchecked")
  private static Map<String, Object> element(final String json) {
    return (Map<String, Object>) JsonReader.parse(json);
  }

  private static List<Object> ends(final List<Map<String, Object>> elements, final String key) {
    return elements.stream().map(e -> e.get(key)).toList();
  }

  static Stream<Arguments> outerEdgesCases() {
    return Stream.of(
        Arguments.of("bottom", "first", "left", List.of(NORTH, DOWN)),
        Arguments.of("bottom", "last", "left", List.of(SOUTH, DOWN)),
        Arguments.of("bottom", "first", "right", List.of(SOUTH, DOWN)),
        Arguments.of("bottom", "last", "right", List.of(NORTH, DOWN)),
        Arguments.of("middle", "inner", "left", List.of()),
        Arguments.of("middle", "only", "right", List.of(NORTH, SOUTH)),
        Arguments.of("top", "only", "left", List.of(NORTH, SOUTH, UP)),
        Arguments.of("top", "inner", "right", List.of(UP)),
        Arguments.of("flap", "inner", "left", List.of(DOWN)));
  }

  @ParameterizedTest
  @MethodSource("outerEdgesCases")
  void findsTheEdgesACellSharesWithTheWall(
      final String seg, final String col, final String side, final List<EdgeStagger.Edge> edges) {
    assertEquals(edges, EdgeStagger.outerEdges(seg, col, side));
  }

  @Test
  void pullsNestedAndProudPartsInFromTheLowEdge() {
    final List<Map<String, Object>> elements =
        elements(
            """
            [{"from":[0,0,0.1],"to":[16,16,2],"faces":{"north":{}}},
             {"from":[2,2,0],"to":[14,14,1],"faces":{"north":{}}},
             {"from":[4,4,0.25],"to":[12,12,1],"faces":{"north":{}}},
             {"from":[-1,0,0.2],"to":[0,16,1],"faces":{"north":{}}},
             {"from":[0,0,0.5],"to":[16,16,1],"faces":{"north":{}}},
             {"from":[0,0,0],"to":[16,16,1],"faces":{"north":{}},"rotation":{"angle":45}},
             {"from":[0,0,0],"to":[16,16,1],"faces":{"south":{}}}]
            """);
    assertTrue(EdgeStagger.stagger(elements, NORTH));
    assertEquals(
        JsonReader.parse("[[0,0,0],[2,2,0.08],[4,4,0.12],[-1,0,0.04],[0,0,0.5],[0,0,0],[0,0,0]]"),
        ends(elements, "from"));
  }

  @Test
  void measuresProudFromTheLeafFrontNotTheCellFace() {
    final EdgeStagger.Edge west = new EdgeStagger.Edge(0, false, 1, 13);
    final List<Map<String, Object>> proud =
        elements("[{\"from\":[0,12.7,0],\"to\":[16,16,16],\"faces\":{\"west\":{}}}]");
    final List<Map<String, Object>> flush =
        elements("[{\"from\":[0,13,0],\"to\":[16,16,16],\"faces\":{\"west\":{}}}]");
    assertTrue(EdgeStagger.stagger(proud, west));
    assertFalse(EdgeStagger.stagger(flush, west));
    assertEquals(JsonReader.parse("[[0.04,12.7,0]]"), ends(proud, "from"));
    assertEquals(JsonReader.parse("[[0,13,0]]"), ends(flush, "from"));
  }

  @Test
  void refusesAnEdgeThroughTheLeafDepth() {
    assertThrows(IllegalArgumentException.class, () -> new EdgeStagger.Edge(1, false, 1, 0));
  }

  @Test
  void isSafeToRunTwice() {
    final List<Map<String, Object>> elements =
        elements(
            """
            [{"from":[0,0,0.1],"to":[16,16,2],"faces":{"north":{}}},
             {"from":[2,2,0],"to":[14,14,1],"faces":{"north":{}}},
             {"from":[-1,0,0.2],"to":[0,16,1],"faces":{"north":{}}}]
            """);
    EdgeStagger.stagger(elements, NORTH);
    assertFalse(EdgeStagger.stagger(elements, NORTH));
  }

  @Test
  void pullsPartsDownFromTheHighEdge() {
    final List<Map<String, Object>> elements =
        elements(
            """
            [{"from":[0,0,0],"to":[16,15.9,16],"faces":{"up":{}}},
             {"from":[0,0,0],"to":[8,16,8],"faces":{"up":{}}},
             {"from":[9,0,9],"to":[16,16,16],"faces":{"up":{}}}]
            """);
    assertTrue(EdgeStagger.stagger(elements, UP));
    assertEquals(JsonReader.parse("[[16,16,16],[8,15.92,8],[16,15.92,16]]"), ends(elements, "to"));
  }

  @Test
  void keepsTheFirstOfTwoEquallyWidePartsOnTheEdge() {
    final List<Map<String, Object>> elements =
        elements(
            """
            [{"from":[0,0,0],"to":[16,16,16],"faces":{"south":{}}},
             {"from":[0,0,0],"to":[16,16,15.8],"faces":{"south":{}}}]
            """);
    assertTrue(EdgeStagger.stagger(elements, SOUTH));
    assertEquals(JsonReader.parse("[[16,16,16],[16,16,15.92]]"), ends(elements, "to"));
  }

  @Test
  void leavesACleanEdgeUnchanged() {
    final List<Map<String, Object>> elements =
        elements("[{\"from\":[0,0,0],\"to\":[16,16,16],\"faces\":{\"down\":{}}}]");
    assertFalse(EdgeStagger.stagger(elements, DOWN));
    assertEquals(List.of(0L, 0L, 0L), elements.get(0).get("from"));
  }

  @Test
  void ignoresAnEmptyList() {
    assertFalse(EdgeStagger.stagger(List.of(), DOWN));
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "{\"from\":[0,0,0],\"to\":[16,16,16],\"faces\":{\"north\":{}}} | 2 | false | true",
        "{\"from\":[0,0,0.29],\"to\":[16,16,16],\"faces\":{\"north\":{}}} | 2 | false | true",
        "{\"from\":[0,0,0.3],\"to\":[16,16,16],\"faces\":{\"north\":{}}} | 2 | false | false",
        "{\"from\":[0,0,0],\"to\":[16,16,16],\"faces\":{\"south\":{}}} | 2 | false | false",
        "{\"from\":[0,0,0],\"to\":[16,15.8,16],\"faces\":{\"up\":{}}} | 1 | true | true",
        "{\"from\":[0,0,0],\"to\":[16,15.7,16],\"faces\":{\"up\":{}}} | 1 | true | false",
        "{\"from\":[0,0.1,0],\"to\":[16,16,16],\"faces\":{\"down\":{}}} | 1 | false | true",
        "{\"from\":[0,0,0],\"to\":[16,16,16],\"faces\":{\"down\":{}},\"rotation\":{}} | 1 | false"
            + " | false"
      })
  void restsOnlyUnrotatedPartsWithAnEndFaceNearTheEdge(
      final String json, final int axis, final boolean high, final boolean rests) {
    assertEquals(rests, EdgeStagger.restsOn(element(json), axis, high));
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "[0,0,0] | [8,8,8] | [4,4,4] | [12,12,12] | 2 | true",
        "[0,0,0] | [8,8,8] | [8,0,0] | [12,8,8] | 2 | false",
        "[0,0,0] | [8,8,8] | [0,8,0] | [8,12,8] | 2 | false",
        "[0,0,0] | [8,8,8] | [0,0,8] | [8,8,12] | 2 | true",
        "[0,0,0] | [8,8,8] | [0,0,8] | [8,8,12] | 1 | false",
        "[0,0,0] | [8,8,8] | [0,8,0] | [8,12,8] | 1 | true"
      })
  void overlapsComparesTheTwoAxesAcrossTheEdge(
      final String aFrom,
      final String aTo,
      final String bFrom,
      final String bTo,
      final int axis,
      final boolean overlap) {
    final Map<String, Object> a = element("{\"from\":" + aFrom + ",\"to\":" + aTo + "}");
    final Map<String, Object> b = element("{\"from\":" + bFrom + ",\"to\":" + bTo + "}");
    assertEquals(overlap, EdgeStagger.overlaps(a, b, EdgeStagger.Edge.slicedCell(axis, false)));
    assertEquals(overlap, EdgeStagger.overlaps(b, a, EdgeStagger.Edge.slicedCell(axis, false)));
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {"[0,0,0] | [16,1,1] | 16", "[-1.5,0,0] | [2,1,1] | 3.5"})
  void widthIsTheSpanAlongX(final String from, final String to, final double width) {
    assertEquals(width, EdgeStagger.width(element("{\"from\":" + from + ",\"to\":" + to + "}"), 0));
  }
}
