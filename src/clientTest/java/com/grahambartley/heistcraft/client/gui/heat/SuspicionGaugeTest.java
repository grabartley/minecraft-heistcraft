package com.grahambartley.heistcraft.client.gui.heat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SuspicionGaugeTest {

  @ParameterizedTest
  @CsvSource({"0,0", "50,50", "100,100", "-5,0", "140,100"})
  @DisplayName("the bar fills in step with suspicion and stays inside the panel")
  void fillsInStep(final int suspicion, final int pixels) {
    assertEquals(pixels, SuspicionGauge.pixelAt(suspicion, 100));
  }

  @Test
  @DisplayName("the bar scales to the panel width")
  void scalesToWidth() {
    assertEquals(60, SuspicionGauge.pixelAt(50, 120));
  }

  @Test
  @DisplayName("the bar warms from grey through amber to red as guards grow wary")
  void warmsAsSuspicionRises() {
    final int calm = SuspicionGauge.color(SuspicionGauge.UNEASY - 1);
    final int uneasy = SuspicionGauge.color(SuspicionGauge.UNEASY);
    final int wary = SuspicionGauge.color(SuspicionGauge.WARY);
    assertEquals(calm, SuspicionGauge.color(0));
    assertNotEquals(calm, uneasy);
    assertNotEquals(uneasy, wary);
    assertEquals(uneasy, SuspicionGauge.color(SuspicionGauge.WARY - 1));
    assertEquals(wary, SuspicionGauge.color(100));
  }
}
