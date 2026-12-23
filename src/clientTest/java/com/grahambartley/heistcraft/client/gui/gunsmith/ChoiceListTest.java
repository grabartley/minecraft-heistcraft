package com.grahambartley.heistcraft.client.gui.gunsmith;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ChoiceListTest {

  @ParameterizedTest(name = "({0}, {1}) from row {2} of {3} choices is {4}")
  @CsvSource({
    "123, 16, 0, 6, 0",
    "138.9, 33.9, 0, 6, 0",
    "139, 16, 0, 6, 1",
    "154.9, 69.9, 0, 6, 5",
    "123, 34, 0, 6, 2",
    "123, 16, 1, 8, 2",
    "139, 52, 2, 10, 9",
    "139, 52, 0, 5, -1",
    "123, 16, 0, 0, -1",
    "122.9, 20, 0, 6, -1",
    "155, 20, 0, 6, -1",
    "130, 15.9, 0, 6, -1",
    "130, 70, 0, 6, -1"
  })
  @DisplayName("a point lands on the choice drawn under it, or on none")
  void at(final double x, final double y, final int row, final int choices, final int index) {
    assertEquals(index, ChoiceList.at(x, y, row, choices));
  }

  @ParameterizedTest
  @CsvSource({
    "123, 16, true, false",
    "155.5, 40, true, false",
    "156, 16, true, true",
    "167.9, 69.9, true, true",
    "168, 40, false, false",
    "156, 70, false, false",
    "122, 40, false, false"
  })
  @DisplayName("the wheel works over the whole list, dragging only over the scroller")
  void over(final double x, final double y, final boolean panel, final boolean scroller) {
    assertEquals(panel, ChoiceList.overPanel(x, y));
    assertEquals(scroller, ChoiceList.overScroller(x, y));
  }

  @ParameterizedTest
  @CsvSource({"0, 0", "1, 0", "6, 0", "7, 1", "8, 1", "9, 2"})
  @DisplayName("rows past the third are hidden until scrolled to")
  void hidden(final int choices, final int rows) {
    assertEquals(rows, ChoiceList.hiddenRows(choices));
  }

  @ParameterizedTest
  @CsvSource({"0, 6, 0", "3, 6, 0", "-1, 9, 0", "1, 9, 1", "5, 9, 2"})
  @DisplayName("scrolling never runs past the first or last full page")
  void clamp(final int row, final int choices, final int expected) {
    assertEquals(expected, ChoiceList.clampRow(row, choices));
  }

  @ParameterizedTest
  @CsvSource({"0, 9, 0", "23.5, 9, 0", "43, 9, 1", "62.5, 9, 2", "500, 9, 2", "62.5, 4, 0"})
  @DisplayName("dragging the scroller goes to the nearest row")
  void drag(final double y, final int choices, final int row) {
    assertEquals(row, ChoiceList.rowForDrag(y, choices));
  }

  @ParameterizedTest
  @CsvSource({"0, 4, 0", "0, 9, 0", "1, 9, 19", "2, 9, 39"})
  @DisplayName("the scroller moves from the top of its track to the bottom")
  void offset(final int row, final int choices, final int down) {
    assertEquals(down, ChoiceList.scrollerOffset(row, choices));
  }
}
