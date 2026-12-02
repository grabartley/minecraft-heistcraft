package com.grahambartley.heistcraft.lock.pick;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PickControlTest {

  @ParameterizedTest
  @CsvSource({"-3,0", "60,60", "999,180"})
  @DisplayName("whatever a client sends is pulled back inside the pick's sweep")
  void clampsTheAngle(final int sent, final int kept) {
    assertEquals(kept, new PickControl(sent, true).angle());
  }

  @Test
  @DisplayName("a resting pick points straight up and turns nothing")
  void restsUpright() {
    assertEquals(90, PickControl.RESTING.angle());
    assertFalse(PickControl.RESTING.turning());
  }
}
