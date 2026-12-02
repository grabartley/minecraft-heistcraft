package com.grahambartley.heistcraft.client.gui.heat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.vault.heat.HeatBand;
import java.util.Arrays;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HeatGaugeTest {

  @ParameterizedTest
  @CsvSource({"0,100,0", "25,100,25", "100,120,120", "60,120,72", "130,100,100"})
  @DisplayName("heat maps onto the bar's width and never past it")
  void mapsToPixels(final int value, final int width, final int expected) {
    assertEquals(expected, HeatGauge.pixelAt(value, width));
  }

  @Test
  @DisplayName("every band has its own colour")
  void bandsDiffer() {
    assertEquals(
        HeatBand.values().length,
        Arrays.stream(HeatBand.values()).map(HeatGauge::color).distinct().count());
  }
}
