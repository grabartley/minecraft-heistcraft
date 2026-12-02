package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StandTurnTest {

  private static Map<String, Object> cube(final List<Object> rotation) {
    final Map<String, Object> cube = new LinkedHashMap<>();
    cube.put("from", Docs.numbers(2L, 13L, 4L));
    cube.put("to", Docs.numbers(6L, 16L, 20L));
    cube.put("origin", Docs.numbers(4L, 14L, 12L));
    if (rotation != null) {
      cube.put("rotation", rotation);
    }
    return cube;
  }

  @ParameterizedTest
  @CsvSource({"false, 45.0", "true, -45.0"})
  void swingsAFlatCubeAboutTheHinge(final boolean turn, final double angle) {
    final Map<String, Object> cube = cube(null);
    StandTurn.apply(cube, 32L, 45.0, turn);
    assertEquals(List.of(32L, 16L, 4L), cube.get("origin"));
    assertEquals(List.of(0L, 0L, angle), cube.get("rotation"));
  }

  @Test
  void treatsAllZeroRotationAsFlat() {
    final Map<String, Object> cube = cube(Docs.numbers(0L, 0.0, 0L));
    StandTurn.apply(cube, 0L, 90.0, false);
    assertEquals(List.of(0L, 0L, 90.0), cube.get("rotation"));
  }

  @Test
  void hidesATiltedCubeShortOfUpright() {
    final Map<String, Object> cube = cube(Docs.numbers(0L, 22.5, 0L));
    StandTurn.apply(cube, 0L, 45.0, false);
    assertEquals(true, cube.get("hidden"));
  }

  @Test
  void liftsATiltedCubeUprightAtNinetyDegrees() {
    final Map<String, Object> cube = cube(Docs.numbers(0L, 22.5, 0L));
    StandTurn.apply(cube, 0L, 90.0, false);
    assertNull(cube.get("hidden"));
    assertEquals(List.of(0L, 18L, 4L), cube.get("from"));
    assertEquals(List.of(3L, 22L, 20L), cube.get("to"));
    assertEquals(List.of(2L, 20L, 12L), cube.get("origin"));
    assertEquals(List.of(22.5, 0L, 0L), cube.get("rotation"));
  }

  @Test
  void liftsTheOtherWayForATurnedLeaf() {
    final Map<String, Object> cube = cube(Docs.numbers(0L, 0L, -10L));
    StandTurn.apply(cube, 16L, 90.0, true);
    assertEquals(List.of(13L, 26L, 4L), cube.get("from"));
    assertEquals(List.of(16L, 30L, 20L), cube.get("to"));
    assertEquals(List.of(-10L, 0L, 0L), cube.get("rotation"));
  }
}
