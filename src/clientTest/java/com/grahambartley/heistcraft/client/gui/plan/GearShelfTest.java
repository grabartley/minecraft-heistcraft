package com.grahambartley.heistcraft.client.gui.plan;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GearShelfTest {

  @ParameterizedTest
  @CsvSource({"0, 1", "16, 1", "32, 1", "33, 2", "48, 2", "49, 3"})
  @DisplayName("the shelf scrolls only once its two rows are full")
  void positions(final int items, final int positions) {
    final GearShelf shelf = new GearShelf(items);

    assertEquals(positions, shelf.positions());
    assertEquals(positions > 1, shelf.overflows());
  }

  @Test
  @DisplayName("scrolling moves one row at a time and stops at both ends")
  void scrolling() {
    final GearShelf shelf = new GearShelf(40);

    assertFalse(shelf.scroll(-1));
    assertTrue(shelf.shows(0));
    assertFalse(shelf.shows(32));

    assertTrue(shelf.scroll(1));
    assertFalse(shelf.shows(0));
    assertTrue(shelf.shows(32));
    assertEquals(1, shelf.rowOf(39));
    assertEquals(7, shelf.columnOf(39));
    assertEquals(2, shelf.position());
    assertFalse(shelf.scroll(1));
  }
}
