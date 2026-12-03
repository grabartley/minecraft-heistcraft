package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class HandlePartTest {

  private final HandlePart part = new HandlePart();

  private List<Map<String, Object>> handle(final String kind, final double size) {
    return part.cubes(
        Recipes.of(
            "{'part':'handle','kind':'"
                + kind
                + "','material':'m','plate':'p','y':16,'inset':4,'base':0.3,'size':"
                + size
                + "}"),
        Recipes.plain(2, 3));
  }

  @ParameterizedTest
  @CsvSource({"ring, 2.5, 10", "ring, 5, 10", "bar, 8, 6", "knob, 2, 4"})
  void everyHandleIsOnBothFacesAndWithinReach(
      final String kind, final double size, final int cubes) {
    final List<Map<String, Object>> made = handle(kind, size);
    assertEquals(cubes, made.size());
    long front = 0;
    for (final Map<String, Object> cube : made) {
      front += PartCubes.to(cube, 0) <= 0 ? 1 : 0;
      assertTrue(PartCubes.from(cube, 0) >= -0.3 - 0.75 - 1e-9);
      assertTrue(PartCubes.to(cube, 0) <= 3.3 + 0.75 + 1e-9);
      assertTrue(PartCubes.from(cube, 2) >= 16 && PartCubes.to(cube, 2) <= 32);
    }
    assertEquals(cubes / 2, front);
  }

  @ParameterizedTest
  @CsvSource({"2.5, 3", "5, 6"})
  void aRingGrowsWithItsSize(final double size, final double plateWidth) {
    final Map<String, Object> plate = handle("ring", size).get(0);
    assertEquals(plateWidth, PartCubes.to(plate, 2) - PartCubes.from(plate, 2));
    assertEquals(28.0, (PartCubes.to(plate, 2) + PartCubes.from(plate, 2)) / 2);
  }

  @ParameterizedTest
  @ValueSource(strings = {"lever", ""})
  void refusesAHandleItDoesNotKnow(final String kind) {
    assertThrows(IllegalArgumentException.class, () -> handle(kind, 2));
  }
}
