package com.grahambartley.heistcraft.tools.structures.vaults.treasury;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OctagonTest {

  @ParameterizedTest
  @CsvSource({"1, 5", "2, 21", "3, 37", "4, 69"})
  void coversTheClippedSquare(final int r, final int count) {
    assertEquals(count, Octagon.around(0, 0, r).size());
  }

  @Test
  void cutsTheCornersAndCentresOnTheGivenColumn() {
    final List<Octagon.Column> cells = Octagon.around(10, 20, 3);
    assertTrue(cells.contains(new Octagon.Column(10, 20)));
    assertTrue(cells.contains(new Octagon.Column(13, 21)));
    assertFalse(cells.contains(new Octagon.Column(13, 23)));
    assertEquals(new Octagon.Column(7, 19), cells.get(0));
  }
}
