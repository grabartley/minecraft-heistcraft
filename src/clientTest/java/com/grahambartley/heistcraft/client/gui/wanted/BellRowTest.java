package com.grahambartley.heistcraft.client.gui.wanted;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BellRowTest {

  private static final int WIDTH = 320;
  private static final int HEIGHT = 240;
  private static final int HOTBAR_LEFT = 69;
  private static final int HOTBAR_RIGHT = 251;
  private static final int OFF_HAND_SLOT_TOP = 217;
  private static final int OFF_HAND_COUNTER_RIGHT = 34;

  @ParameterizedTest
  @CsvSource({"1", "2", "3"})
  @DisplayName("on the left the bells end just before the hotbar, clear of an off hand gun's count")
  void left(final int bells) {
    final BellRow row = BellRow.of(WIDTH, HEIGHT, bells, false, true);
    assertEquals(HOTBAR_LEFT - 6, row.leftOf(bells - 1) + BellRow.SIZE);
    assertTrue(row.left() >= OFF_HAND_COUNTER_RIGHT);
  }

  @Test
  @DisplayName("on the right the first bell starts just after the hotbar")
  void right() {
    final BellRow row = BellRow.of(WIDTH, HEIGHT, 3, true, false);
    assertEquals(HOTBAR_RIGHT + 6, row.leftOf(0));
    assertEquals(HOTBAR_RIGHT + 16, row.leftOf(1));
  }

  @Test
  @DisplayName("bells beside the hotbar take the 16 pixels under their top, and no others take any")
  void heightOnRight() {
    assertEquals(16, BellRow.heightOnRight(3, true, false));
    assertEquals(0, BellRow.heightOnRight(3, true, true));
    assertEquals(0, BellRow.heightOnRight(3, false, false));
    assertEquals(0, BellRow.heightOnRight(0, true, false));
  }

  @Test
  @DisplayName("the bells rise above the off hand slot while it shows")
  void aboveTheOffHand() {
    assertEquals(HEIGHT - 16, BellRow.of(WIDTH, HEIGHT, 1, false, false).top());
    assertTrue(BellRow.of(WIDTH, HEIGHT, 1, false, true).top() + BellRow.SIZE < OFF_HAND_SLOT_TOP);
  }
}
