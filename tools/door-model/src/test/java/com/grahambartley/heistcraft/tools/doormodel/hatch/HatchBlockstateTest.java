package com.grahambartley.heistcraft.tools.doormodel.hatch;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HatchBlockstateTest {

  @SuppressWarnings("unchecked")
  @ParameterizedTest
  @CsvSource({"south, 90", "west, 180", "north, 270"})
  void aComposedHatchDrawsOnlyItsHingeTurnedToFace(final String facing, final long y) {
    final Map<String, Object> variants =
        (Map<String, Object>) HatchBlockstate.composed("oak_hatch").get("variants");
    assertEquals(8, variants.size());
    assertEquals(
        Map.of("model", "heistcraft:block/oak_hatch"),
        variants.get("facing=" + facing + ",open=false"));
    assertEquals(
        Map.of("model", "heistcraft:block/oak_hatch_hinge", "y", y),
        variants.get("facing=" + facing + ",open=true"));
  }

  @SuppressWarnings("unchecked")
  @Test
  void anEastFacingComposedHatchDrawsItsHingeUnturned() {
    assertEquals(
        Map.of("model", "heistcraft:block/oak_hatch_hinge"),
        ((Map<String, Object>) HatchBlockstate.composed("oak_hatch").get("variants"))
            .get("facing=east,open=true"));
  }
}
