package com.grahambartley.heistcraft.wanted;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WantedPricesTest {

  @ParameterizedTest
  @CsvSource({"1,1", "2,1", "3,2", "10,5", "24,12", "42,21"})
  @DisplayName("an honest villager adds half the price, rounded up")
  void markup(final int price, final int extra) {
    assertEquals(extra, WantedPrices.markup(price));
  }
}
