package com.grahambartley.heistcraft.tools.doormodel.slice;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class FaceClipTest {

  @SuppressWarnings("unchecked")
  private static List<Object> list(final String text) {
    return (List<Object>) JsonReader.parse(text);
  }

  private static Map<String, Object> face(final String uv) {
    return Map.of("uv", list(uv));
  }

  static Stream<Arguments> clipCases() {
    return Stream.of(
        Arguments.of(
            "north",
            "[0,0,16,16]",
            "[0,0,0]",
            "[16,16,2]",
            "[0,0,0]",
            "[8,16,2]",
            "[8.0,0.0,16.0,16.0]"),
        Arguments.of(
            "south",
            "[0,0,16,16]",
            "[0,0,0]",
            "[16,16,2]",
            "[0,0,0]",
            "[8,16,2]",
            "[0.0,0.0,8.0,16.0]"),
        Arguments.of(
            "south",
            "[0,0,16,16]",
            "[0,0,0]",
            "[16,16,2]",
            "[0,0,0]",
            "[16,4,2]",
            "[0.0,12.0,16.0,16.0]"),
        Arguments.of(
            "up",
            "[0,0,16,4]",
            "[0,0,0]",
            "[16,16,4]",
            "[4,0,1]",
            "[12,16,3]",
            "[4.0,1.0,12.0,3.0]"),
        Arguments.of(
            "east",
            "[2,4,6,12]",
            "[0,0,0]",
            "[2,16,8]",
            "[0,8,2]",
            "[2,16,8]",
            "[2.0,4.0,5.0,8.0]"),
        Arguments.of(
            "west",
            "[16,0,0,16]",
            "[0,0,0]",
            "[2,16,16]",
            "[0,0,0]",
            "[2,16,4]",
            "[16.0,0.0,12.0,16.0]"),
        Arguments.of(
            "north", "[1,2,3,4]", "[5,0,0]", "[5,16,0]", "[5,0,0]", "[5,8,0]", "[1,3.0,3,4.0]"));
  }

  @ParameterizedTest
  @MethodSource("clipCases")
  void cropsTheUvToThePartOfTheCubeThatIsKept(
      final String name,
      final String uv,
      final String from,
      final String to,
      final String newFrom,
      final String newTo,
      final String expected) {
    assertEquals(
        list(expected),
        FaceClip.clip(name, face(uv), list(from), list(to), list(newFrom), list(newTo)));
  }

  @Test
  void leavesTheUvAloneWhenNothingIsCut() {
    assertEquals(
        list("[2.0,3.0,10.0,11.0]"),
        FaceClip.clip(
            "east",
            face("[2,3,10,11]"),
            list("[0,0,0]"),
            list("[4,8,8]"),
            list("[0,0,0]"),
            list("[4,8,8]")));
  }

  @Test
  void doesNotChangeTheFacesOwnUv() {
    final Map<String, Object> face = face("[0,0,16,16]");
    FaceClip.clip(
        "north", face, list("[0,0,0]"), list("[16,16,2]"), list("[0,0,0]"), list("[8,8,2]"));
    assertEquals(list("[0,0,16,16]"), face.get("uv"));
  }
}
