package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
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

  @ParameterizedTest
  @CsvSource({"5, 8", "7, 11"})
  void aLockboxIsOneBoxThroughTheLeafWithAKeyholeAndAPullOnEachFace(
      final double width, final double height) {
    final List<Map<String, Object>> made = handle("lockbox", width);
    assertEquals(5, made.size());
    final Map<String, Object> box = made.get(0);
    assertEquals("p", box.get("name"));
    assertEquals(-0.3, PartCubes.from(box, 0));
    assertEquals(3.3, PartCubes.to(box, 0));
    assertEquals(width, PartCubes.to(box, 2) - PartCubes.from(box, 2));
    assertEquals(height, PartCubes.to(box, 1) - PartCubes.from(box, 1));
    for (final Map<String, Object> cube : made.subList(1, made.size())) {
      assertTrue(PartCubes.from(cube, 1) >= PartCubes.from(box, 1));
      assertTrue(PartCubes.to(cube, 1) <= PartCubes.to(box, 1));
      assertTrue(PartCubes.to(cube, 0) <= -0.3 || PartCubes.from(cube, 0) >= 3.3);
    }
  }

  @Test
  void aHandleCanFollowARailOfTheLayout() {
    final LeafLayout railed =
        LeafLayout.of(
            Recipes.of(
                "{'stile':2,'topRail':2,'bottomRail':2,'rails':{'at':[21,43],'thickness':2}}"),
            new LeafSize(2, 4));
    assertEquals(21, HandlePart.y(Recipes.of("{'y':{'rail':0}}"), railed));
    assertEquals(43, HandlePart.y(Recipes.of("{'y':{'rail':1}}"), railed));
    assertEquals(14, HandlePart.y(Recipes.of("{}"), railed));
    assertThrows(
        IllegalArgumentException.class, () -> HandlePart.y(Recipes.of("{'y':{'rail':2}}"), railed));
  }

  @ParameterizedTest
  @CsvSource({"ring, 1, 1", "ring, 3, 5", "bar, 2, 3", "knob, 4, 2", "lockbox, 5, 5"})
  void aHandleInTheMiddleIsCentredOnTheLeaf(final String kind, final int width, final int height) {
    final LeafSize size = new LeafSize(width, height);
    final LeafLayout layout =
        LeafLayout.of(Recipes.of("{'stile':2,'topRail':2,'bottomRail':2}"), size);
    final List<Map<String, Object>> cubes =
        new HandlePart()
            .cubes(
                Recipes.of("{'kind':'" + kind + "','material':'m','y':'middle','size':4}"), layout);
    final double low =
        cubes.stream().mapToDouble(cube -> PartCubes.from(cube, 1)).min().orElseThrow();
    final double high =
        cubes.stream().mapToDouble(cube -> PartCubes.to(cube, 1)).max().orElseThrow();
    assertEquals(size.high() / 2, (low + high) / 2, 1e-9);
  }
}
