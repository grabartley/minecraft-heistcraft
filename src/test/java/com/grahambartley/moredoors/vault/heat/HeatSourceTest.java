package com.grahambartley.moredoors.vault.heat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.EnglishText;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HeatSourceTest {

  @Test
  @DisplayName("every source is named in English for the heat panel")
  void everySourceHasText() {
    for (final HeatSource source : HeatSource.values()) {
      assertTrue(
          EnglishText.hasTextFor("more-doors.hud.heat.source." + source.key()),
          "No text for " + source);
    }
  }

  @ParameterizedTest
  @CsvSource({
    "TRESPASS,15",
    "PICKING_SEEN,15",
    "FIGHTING,15",
    "TRIPWIRE,12",
    "LOUD_MOVEMENT,1",
    "EXTRA_BOX,8"
  })
  @DisplayName("each source carries its own heat")
  void heats(final HeatSource source, final int heat) {
    assertEquals(heat, source.heat());
  }
}
