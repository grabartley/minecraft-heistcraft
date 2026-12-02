package com.grahambartley.heistcraft.client.gui.heat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.heat.HeatSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HeatRiseLineTest {

  private static final HeatRiseLine LINE = new HeatRiseLine(HeatSource.TRESPASS, 15, 100L);

  @Test
  @DisplayName("a line stays solid, then fades over its last second")
  void fades() {
    assertEquals(1.0, LINE.opacityAt(100.0));
    assertEquals(0.5, LINE.opacityAt(170.0));
    assertEquals(0.0, LINE.opacityAt(180.0));
  }

  @Test
  @DisplayName("a line is gone once its time is up")
  void goes() {
    assertFalse(LINE.goneBy(179L));
    assertTrue(LINE.goneBy(180L));
  }

  @Test
  @DisplayName("adding to a line sums the rise and restarts its time")
  void adds() {
    assertEquals(new HeatRiseLine(HeatSource.TRESPASS, 30, 150L), LINE.plus(15, 150L));
  }
}
