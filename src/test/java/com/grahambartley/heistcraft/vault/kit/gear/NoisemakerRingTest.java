package com.grahambartley.heistcraft.vault.kit.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class NoisemakerRingTest {

  @Test
  @DisplayName("it rings six times over 3 seconds after landing, then stops")
  void ringsForThreeSeconds() {
    assertEquals(60, NoisemakerRing.RINGING_TICKS);
    assertEquals(6, IntStream.range(-20, 200).filter(NoisemakerRing::ringsAt).count());
    assertTrue(NoisemakerRing.ringsAt(0));
    assertTrue(NoisemakerRing.ringsAt(50));
    assertFalse(NoisemakerRing.ringsAt(60));
    assertFalse(NoisemakerRing.ringsAt(-10));
  }

  @Test
  @DisplayName("the rings alternate between a high and a low note")
  void alternates() {
    assertTrue(NoisemakerRing.highNoteAt(0));
    assertFalse(NoisemakerRing.highNoteAt(10));
    assertTrue(NoisemakerRing.highNoteAt(20));
  }

  @Test
  @DisplayName("it is done once the 3 seconds are up")
  void done() {
    assertFalse(NoisemakerRing.doneAt(59));
    assertTrue(NoisemakerRing.doneAt(60));
  }
}
