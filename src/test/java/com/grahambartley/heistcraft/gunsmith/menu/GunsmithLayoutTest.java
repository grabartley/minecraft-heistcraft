package com.grahambartley.heistcraft.gunsmith.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GunsmithLayoutTest {

  private static final int SLOT = GunsmithLayout.SLOT;
  private static final int RESULT_FRAME = 26;

  @Test
  @DisplayName("the panel is the size of every vanilla container screen with three rows")
  void vanillaSize() {
    assertEquals(176, GunsmithLayout.WIDTH);
    assertEquals(166, GunsmithLayout.HEIGHT);
    assertEquals(8, GunsmithLayout.INVENTORY_X);
    assertEquals(GunsmithLayout.INVENTORY_Y + 3 * SLOT + 4, GunsmithLayout.HOTBAR_Y);
    assertEquals(GunsmithLayout.HEIGHT - 24, GunsmithLayout.HOTBAR_Y);
  }

  @Test
  @DisplayName("the grid, output, list and scroller sit left to right without touching")
  void leftToRight() {
    final int gridRight = GunsmithLayout.GRID.x() + 3 * SLOT;
    final int frameLeft = GunsmithLayout.RESULT.x() - (RESULT_FRAME - 16) / 2;
    final int listRight =
        GunsmithLayout.CHOICES.x() + GunsmithLayout.CHOICE_COLUMNS * GunsmithLayout.CHOICE_WIDTH;
    assertTrue(gridRight < frameLeft);
    assertTrue(frameLeft + RESULT_FRAME < GunsmithLayout.CHOICES.x());
    assertTrue(listRight < GunsmithLayout.SCROLLER.x());
    assertTrue(
        GunsmithLayout.SCROLLER.x() + GunsmithLayout.SCROLLER_WIDTH <= GunsmithLayout.WIDTH - 7);
  }

  @Test
  @DisplayName(
      "the output is level with the middle of the grid, and all of it is above the inventory")
  void topToBottom() {
    assertEquals(GunsmithLayout.GRID.y() + SLOT, GunsmithLayout.RESULT.y());
    assertTrue(GunsmithLayout.GRID.y() + 3 * SLOT < GunsmithLayout.INVENTORY_LABEL_Y);
    assertTrue(
        GunsmithLayout.CHOICES.y() + GunsmithLayout.SCROLL_TRACK
            < GunsmithLayout.INVENTORY_LABEL_Y);
    assertEquals(GunsmithLayout.CHOICES.y(), GunsmithLayout.SCROLLER.y());
  }
}
