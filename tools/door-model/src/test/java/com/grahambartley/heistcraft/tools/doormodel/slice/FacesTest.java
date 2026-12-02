package com.grahambartley.heistcraft.tools.doormodel.slice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class FacesTest {

  @ParameterizedTest
  @CsvSource({"x, 0", "y, 1", "z, 2"})
  void mapsAnAxisNameToItsIndex(final String name, final int index) {
    assertEquals(index, Faces.axis(name));
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "X", "w", "xy"})
  void rejectsAnythingThatIsNotAnAxis(final String name) {
    assertThrows(IllegalArgumentException.class, () -> Faces.axis(name));
  }

  @ParameterizedTest
  @CsvSource({
    "north, x, true, y",
    "south, x, false, y",
    "east, z, true, y",
    "west, z, false, y",
    "up, x, false, z",
    "down, x, false, z"
  })
  void givesEachFaceItsTextureAxes(
      final String face, final String u, final boolean reversed, final String v) {
    assertEquals(new Faces.Axes(u, reversed, v), Faces.AXES.get(face));
  }

  @ParameterizedTest
  @CsvSource({
    "north, z, false",
    "south, z, true",
    "west, x, false",
    "east, x, true",
    "down, y, false",
    "up, y, true"
  })
  void givesEachFaceTheAxisAndEndItLooksOutOf(
      final String face, final String axis, final boolean high) {
    assertEquals(new Faces.Normal(axis, high), Faces.NORMALS.get(face));
  }

  @Test
  void listsFacesInBlockModelOrder() {
    assertEquals(List.of("north", "south", "east", "west", "up", "down"), Faces.ORDER);
  }

  @Test
  void listsNormalsInAxisPairOrder() {
    assertEquals(List.of("north", "south", "west", "east", "down", "up"), Faces.NORMAL_ORDER);
  }
}
