package com.grahambartley.heistcraft.vault.heat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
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
          EnglishText.hasTextFor("heistcraft.hud.heat.source." + source.key()),
          "No text for " + source);
    }
  }

  @ParameterizedTest
  @CsvSource({
    "TRESPASS,15",
    "PICKING_SEEN,15",
    "PICKPOCKETING_SEEN,15",
    "FIGHTING,15",
    "TRIPWIRE,12",
    "LOUD_MOVEMENT,1",
    "EXTRA_BOX,8",
    "COVER_BLOWN,0",
    "EXPLOSIVE,0",
    "PISTOL_SHOT,10",
    "HEAVY_SHOT,15",
    "BODY_FOUND,20",
    "GUARD_OUT,10",
    "GUARD_WOKE,0",
    "BLOOD,0"
  })
  @DisplayName("each source carries its own heat")
  void heats(final HeatSource source, final int heat) {
    assertEquals(heat, source.heat());
  }
}
