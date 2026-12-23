package com.grahambartley.heistcraft.tools.structures.vaults.reserve;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.structures.template.Fixture;
import com.grahambartley.heistcraft.tools.structures.template.Pos;
import com.grahambartley.heistcraft.tools.structures.template.Template;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ReserveGalleryTest {

  @ParameterizedTest
  @CsvSource({"a, 12, 30", "b, 20, 36"})
  void opensSideDoorsWhereTheVariantSays(final String variant, final int north, final int south) {
    final Template t = ReserveGallery.build(variant);
    assertEquals("heistcraft:side_door_seed[facing=north]", t.get(north, 2, 0));
    assertEquals("heistcraft:side_door_seed[facing=south]", t.get(south, 2, ReserveGallery.D - 1));
  }

  @ParameterizedTest
  @CsvSource({"a", "b"})
  void placesNineSensorsOnTheFloor(final String variant) {
    final Template t = ReserveGallery.build(variant);
    final int[][] sensors =
        variant.equals("a") ? ReserveGallery.SENSORS_A : ReserveGallery.SENSORS_B;
    for (final int[] sensor : sensors) {
      assertTrue(t.get(sensor[0], 2, sensor[1]).startsWith("minecraft:sculk_sensor["));
    }
  }

  @ParameterizedTest
  @CsvSource({"a"})
  void hasAnEntranceAWayOutAndARescueBox(final String variant) {
    final var kinds = ReserveGallery.build(variant).fixtures().stream().map(Fixture::kind).toList();
    assertTrue(kinds.containsAll(List.of("entrance", "way_out", "warden_post", "box_rescue")));
  }

  @Test
  void marksTheEntranceUnderTheShaft() {
    assertEquals(
        List.of(new Pos(5, 2, 4)),
        ReserveGallery.build("a").fixtures().stream()
            .filter(f -> f.kind().equals("entrance"))
            .map(Fixture::pos)
            .toList());
  }
}
