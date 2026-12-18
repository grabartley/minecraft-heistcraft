package com.grahambartley.heistcraft.client.gui.gunsmith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.gunsmith.menu.GunsmithLayout;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GunsmithPickerTest {

  @ParameterizedTest
  @CsvSource({"0, 0, 0", "15, 17, 0", "0, 18, 1", "8, 53, 2", "8, 71, 3"})
  @DisplayName("a point in the picker column lands on the row under it")
  void rows(final double x, final double y, final int row) {
    assertEquals(row, GunsmithPicker.row(x, y));
  }

  @ParameterizedTest
  @CsvSource({"-1, 5", "16, 5", "5, -1", "5, 72"})
  @DisplayName("a point outside the column lands on no row")
  void outside(final double x, final double y) {
    assertEquals(-1, GunsmithPicker.row(x, y));
  }

  @Test
  @DisplayName("over covers exactly one picker button")
  void over() {
    assertTrue(GunsmithPicker.over(0, 0));
    assertTrue(
        GunsmithPicker.over(GunsmithLayout.PICKER_WIDTH - 1, GunsmithLayout.PICKER_HEIGHT - 1));
    assertFalse(GunsmithPicker.over(GunsmithLayout.PICKER_WIDTH, 0));
    assertFalse(GunsmithPicker.over(0, GunsmithLayout.PICKER_HEIGHT));
  }

  @ParameterizedTest
  @CsvSource({"0, 2, 0", "3, 2, 0", "-2, 9, 0", "9, 9, 5", "3, 9, 3", "1, 4, 0", "2, 5, 1"})
  @DisplayName("scrolling never runs past the first or last full page of matches")
  void clamp(final int scroll, final int matches, final int expected) {
    assertEquals(expected, GunsmithPicker.clampScroll(scroll, matches));
  }
}
