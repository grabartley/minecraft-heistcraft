package com.grahambartley.heistcraft.client.gui.downed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.network.DownedPayload;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DownedReadoutTest {

  private final DownedReadout readout = new DownedReadout();

  @BeforeEach
  void nothingShown() {
    assertFalse(readout.down());
    assertFalse(readout.reviving());
  }

  @ParameterizedTest(name = "{0} ticks left shows {1} seconds")
  @CsvSource({"600, 30, 100", "599, 30, 99", "300, 15, 50", "1, 1, 0", "0, 0, 0"})
  @DisplayName("the time left counts down in whole seconds and empties the bar")
  void timeLeft(final int left, final int seconds, final int pixels) {
    readout.receive(new DownedPayload(left, 600, 0, ""));
    assertTrue(readout.down());
    assertEquals(seconds, readout.secondsLeft());
    assertEquals(pixels, readout.bleedPixels(100));
  }

  @Test
  @DisplayName("both bars move on between the server's messages and stop at their ends")
  void movesOn() {
    readout.receive(new DownedPayload(21, 600, 58, "Ann"));
    readout.tick();
    assertEquals(1, readout.secondsLeft());
    assertEquals(59, readout.revivePixels(60));
    for (int tick = 0; tick < 40; tick++) {
      readout.tick();
    }
    assertEquals(0, readout.secondsLeft());
    assertEquals(60, readout.revivePixels(60));
    assertEquals("Ann", readout.other());
  }

  @Test
  @DisplayName("a reviver who is not down sees only the revive")
  void reviver() {
    readout.receive(new DownedPayload(0, 0, 30, "Ben"));
    assertFalse(readout.down());
    assertTrue(readout.reviving());
    assertEquals(0, readout.bleedPixels(100));
    readout.clear();
    assertFalse(readout.reviving());
  }
}
