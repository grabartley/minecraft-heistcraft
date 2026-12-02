package com.grahambartley.heistcraft.client.render.siren;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SirenTintTest {

  private static final int WHITE = 0xFF808080;

  @ParameterizedTest
  @CsvSource({"0,1.0", "15,0.0"})
  @DisplayName("unlit blocks and a silent siren keep their colour")
  void leavesColourAlone(final int blockLight, final double strength) {
    assertEquals(WHITE, SirenTint.tinted(WHITE, blockLight, strength));
  }

  @Test
  @DisplayName("full block light at full strength turns red and keeps its alpha")
  void turnsRed() {
    final int tinted = SirenTint.tinted(WHITE, 15, 1.0);
    assertEquals(0xFF, tinted >>> 24);
    assertTrue((tinted & 0xFF) > 0x80);
    assertTrue(((tinted >> 8) & 0xFF) < 0x20);
    assertTrue(((tinted >> 16) & 0xFF) < 0x20);
  }
}
