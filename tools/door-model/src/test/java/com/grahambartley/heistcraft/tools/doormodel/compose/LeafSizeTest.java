package com.grahambartley.heistcraft.tools.doormodel.compose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LeafSizeTest {

  @Test
  void listsEveryHatchLeafFromOneByOneToFiveByFive() {
    assertEquals(25, LeafSize.all(LeafSize.LOWEST).size());
    assertEquals(new LeafSize(1, 1), LeafSize.all(LeafSize.LOWEST).get(0));
  }

  @Test
  void listsEveryLeafFromOneByTwoToFiveByFive() {
    assertEquals(20, LeafSize.all(LeafSize.LOWEST_DOOR).size());
    assertEquals(new LeafSize(1, 2), LeafSize.all(LeafSize.LOWEST_DOOR).get(0));
    assertEquals(new LeafSize(5, 5), LeafSize.all(LeafSize.LOWEST_DOOR).get(19));
  }

  @ParameterizedTest
  @CsvSource({"1, 2, 16, 32, 1x2", "3, 4, 48, 64, 3x4", "5, 5, 80, 80, 5x5"})
  void measuresALeafInPixels(
      final int width, final int height, final double wide, final double high, final String id) {
    final LeafSize size = new LeafSize(width, height);
    assertEquals(wide, size.wide());
    assertEquals(high, size.high());
    assertEquals(id, size.id());
  }

  @ParameterizedTest
  @CsvSource({"0, 2", "6, 2", "1, 0", "1, 6"})
  void refusesASizeNoDoorCanBe(final int width, final int height) {
    assertThrows(IllegalArgumentException.class, () -> new LeafSize(width, height));
  }
}
