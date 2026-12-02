package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SealedOpeningTest {

  private static final SealedOpening TWO_WIDE = new SealedOpening(10, 5, 20, "south", 2, 3);

  @Test
  @DisplayName("a door spans clockwise from its facing")
  void spansClockwise() {
    assertEquals(6, TWO_WIDE.closedCells().size());
    assertArrayEquals(new int[] {9, 7, 20}, TWO_WIDE.closedCells().get(5));
  }

  @Test
  @DisplayName("a door swings out along its facing by its width less one")
  void swingsOut() {
    assertEquals(3, TWO_WIDE.swingCells().size());
    assertArrayEquals(new int[] {10, 5, 21}, TWO_WIDE.swingCells().getFirst());
  }
}
