package com.grahambartley.heistcraft.tools.doormodel.slice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class MirrorTest {

  private static final String TURNED =
      """
      {"from":[1,2,3],"to":[4,5,6.5],"faces":{
        "north":{"uv":[1,2,3,4],"texture":"#a"},
        "up":{"uv":[5,6,7,8],"texture":"#b","tintindex":0},
        "east":{"uv":[0,0,3.5,3],"texture":"#a"}},
       "rotation":{"origin":[8,8,4.25],"axis":"%s","angle":%s,"rescale":true}}""";

  @SuppressWarnings("unchecked")
  private static Map<String, Object> map(final String text) {
    return (Map<String, Object>) JsonReader.parse(text);
  }

  static Stream<Arguments> turns() {
    return Stream.of(
        Arguments.of("y", "22.5", "-22.5"),
        Arguments.of("x", "45", "-45"),
        Arguments.of("z", "-45", "-45"));
  }

  @ParameterizedTest
  @MethodSource("turns")
  void mirrorsBoxFacesAndPivotAcrossTheMiddleOfZ(
      final String axis, final String angle, final String mirrored) {
    final String expected =
        """
        {"from":[1,2,9.5],"to":[4,5,13],"faces":{
          "south":{"uv":[3,2,1,4],"texture":"#a"},
          "up":{"uv":[5,8,7,6],"texture":"#b","tintindex":0},
          "east":{"uv":[3.5,0,0,3],"texture":"#a"}},
         "rotation":{"origin":[8,8,11.75],"axis":"%s","angle":%s,"rescale":true}}"""
            .formatted(axis, mirrored);
    assertEquals(map(expected), Mirror.z(map(TURNED.formatted(axis, angle))));
  }

  static Stream<Arguments> faces() {
    return Stream.of(
        Arguments.of("north", "south", "[3,2,1,4]"),
        Arguments.of("south", "north", "[3,2,1,4]"),
        Arguments.of("east", "east", "[3,2,1,4]"),
        Arguments.of("west", "west", "[3,2,1,4]"),
        Arguments.of("up", "up", "[1,4,3,2]"),
        Arguments.of("down", "down", "[1,4,3,2]"));
  }

  @ParameterizedTest
  @MethodSource("faces")
  void swapsNorthAndSouthAndFlipsEachFaceAlongTheMirroredAxis(
      final String name, final String mirroredName, final String uv) {
    final Map<String, Object> e =
        map(
            "{\"from\":[0,0,0],\"to\":[16,16,16],\"faces\":{\"%s\":{\"uv\":[1,2,3,4]}}}"
                .formatted(name));
    assertEquals(map("{\"%s\":{\"uv\":%s}}".formatted(mirroredName, uv)), Mirror.z(e).get("faces"));
  }

  @ParameterizedTest
  @CsvSource({"west, 90", "east, 270", "north, 90", "up, 90", "down, 270"})
  void aQuarterTurnedFaceKeepsItsTextureWhereTheMirrorDoesNotMove(
      final String name, final int rotation) {
    final boolean flat = name.equals("up") || name.equals("down");
    final Map<String, Object> e =
        map(
            "{\"from\":[0,4,3],\"to\":[3,5,9],\"faces\":{\"%s\":{\"uv\":[4,3,5,9],\"rotation\":%d}}}"
                .formatted(name, rotation));
    final Map<?, ?> faces = (Map<?, ?>) Mirror.z(e).get("faces");
    final Map<?, ?> face = (Map<?, ?>) faces.values().iterator().next();
    assertEquals(
        flat ? List.of(5.0, 3.0, 4.0, 9.0) : List.of(4.0, 9.0, 5.0, 3.0),
        ((List<?>) face.get("uv")).stream().map(n -> ((Number) n).doubleValue()).toList());
  }

  @Test
  void keepsAnElementCentredInZInPlaceAndAddsNoRotation() {
    final Map<String, Object> m = Mirror.z(map("{\"from\":[0,0,4],\"to\":[3,16,12],\"faces\":{}}"));
    assertEquals(map("{\"from\":[0,0,4],\"to\":[3,16,12],\"faces\":{}}"), m);
    assertFalse(m.containsKey("rotation"));
  }

  @Test
  void mirroringTwiceGivesBackTheOriginal() {
    final Map<String, Object> e = map(TURNED.formatted("y", "22.5"));
    assertEquals(e, Mirror.z(Mirror.z(e)));
  }

  @Test
  void leavesTheInputElementUntouched() {
    final Map<String, Object> e = map(TURNED.formatted("y", "22.5"));
    Mirror.z(e);
    assertEquals(map(TURNED.formatted("y", "22.5")), e);
  }
}
