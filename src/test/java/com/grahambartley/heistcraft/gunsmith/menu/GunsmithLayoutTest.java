package com.grahambartley.heistcraft.gunsmith.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.gunsmith.GunModSlots;
import com.grahambartley.heistcraft.gunsmith.menu.GunsmithLayout.Point;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GunsmithLayoutTest {

  private static final int SLOT = GunsmithLayout.SLOT;

  private static boolean overlap(final Point a, final Point b) {
    return Math.abs(a.x() - b.x()) < SLOT && Math.abs(a.y() - b.y()) < SLOT;
  }

  private static void assertInsideTopPanel(final Point point) {
    assertTrue(point.x() >= 0 && point.x() + 16 <= GunsmithLayout.WIDTH, point + " fits across");
    assertTrue(
        point.y() >= 0 && point.y() + 16 < GunsmithLayout.INVENTORY_LABEL_Y,
        point + " sits above the inventory");
  }

  private static void assertNoOverlaps(final List<Point> points) {
    for (int i = 0; i < points.size(); i++) {
      assertInsideTopPanel(points.get(i));
      for (int j = i + 1; j < points.size(); j++) {
        assertFalse(overlap(points.get(i), points.get(j)), points.get(i) + " and " + points.get(j));
      }
    }
  }

  @Test
  @DisplayName("the panel is 176 wide, like every vanilla container screen")
  void vanillaWidth() {
    assertEquals(176, GunsmithLayout.WIDTH);
    assertEquals(8, GunsmithLayout.INVENTORY_X);
    assertEquals(GunsmithLayout.INVENTORY_Y + 3 * SLOT + 4, GunsmithLayout.HOTBAR_Y);
    assertEquals(GunsmithLayout.HEIGHT - 24, GunsmithLayout.HOTBAR_Y);
  }

  @Test
  @DisplayName("assemble's grid, output and picker do not overlap")
  void assemble() {
    final List<Point> points = new ArrayList<>();
    for (int i = 0; i < 9; i++) {
      points.add(
          new Point(
              GunsmithLayout.GRID.x() + i % 3 * SLOT, GunsmithLayout.GRID.y() + i / 3 * SLOT));
    }
    points.add(GunsmithLayout.ASSEMBLE_RESULT);
    assertNoOverlaps(points);
    final int pickerRight = GunsmithLayout.PICKER.x() + GunsmithLayout.PICKER_WIDTH;
    assertTrue(pickerRight <= GunsmithLayout.WIDTH - 7);
    assertTrue(GunsmithLayout.PICKER.x() >= GunsmithLayout.ASSEMBLE_RESULT.x() + SLOT + 4);
    assertTrue(
        GunsmithLayout.PICKER.y() + GunsmithLayout.PICKER_ROWS * GunsmithLayout.PICKER_HEIGHT
            < GunsmithLayout.INVENTORY_LABEL_Y);
  }

  @Test
  @DisplayName("load's slots and mode button do not overlap")
  void load() {
    assertNoOverlaps(
        List.of(
            GunsmithLayout.CASING,
            GunsmithLayout.POWDER,
            GunsmithLayout.BULLET,
            GunsmithLayout.MODIFIER,
            GunsmithLayout.LOAD_RESULT,
            GunsmithLayout.ROUNDS,
            GunsmithLayout.MAGAZINE));
    assertTrue(
        GunsmithLayout.MODE_BUTTON.y() + GunsmithLayout.MODE_HEIGHT
            < GunsmithLayout.INVENTORY_LABEL_Y);
    assertTrue(GunsmithLayout.MODE_BUTTON.y() >= GunsmithLayout.BULLET.y() + 16);
  }

  @Test
  @DisplayName(
      "modify follows the PRD: gun left, optic above, finish top right, muzzle and barrel left, stock right, underbarrel and magazine below")
  void modify() {
    final List<Point> points = new ArrayList<>(GunsmithLayout.MOD_SLOTS.values());
    points.add(GunsmithLayout.GUN);
    assertNoOverlaps(points);
    final Point top = GunsmithLayout.PREVIEW_TOP_LEFT;
    final Point bottom = GunsmithLayout.PREVIEW_BOTTOM_RIGHT;
    final Point optic = GunsmithLayout.MOD_SLOTS.get(GunModSlots.OPTIC);
    final Point finish = GunsmithLayout.MOD_SLOTS.get(GunModSlots.FINISH);
    final Point muzzle = GunsmithLayout.MOD_SLOTS.get(GunModSlots.MUZZLE);
    final Point barrel = GunsmithLayout.MOD_SLOTS.get(GunModSlots.BARREL);
    final Point stock = GunsmithLayout.MOD_SLOTS.get(GunModSlots.STOCK);
    final Point under = GunsmithLayout.MOD_SLOTS.get(GunModSlots.UNDERBARREL);
    final Point magazine = GunsmithLayout.MOD_SLOTS.get(GunModSlots.MAGAZINE);
    assertTrue(GunsmithLayout.GUN.x() < muzzle.x());
    assertTrue(optic.y() + 16 <= top.y());
    assertTrue(finish.x() > stock.x() && finish.y() <= optic.y());
    assertTrue(muzzle.x() + 16 <= top.x() && barrel.x() + 16 <= top.x());
    assertEquals(muzzle.x(), barrel.x());
    assertTrue(muzzle.y() < barrel.y());
    assertTrue(stock.x() >= bottom.x());
    assertTrue(under.y() >= bottom.y() && magazine.y() >= bottom.y());
    assertEquals(under.y(), magazine.y());
    assertTrue(under.x() < magazine.x());
    assertTrue(under.y() + 16 <= GunsmithLayout.INVENTORY_LABEL_Y);
  }

  @Test
  @DisplayName("tabs sit side by side above the panel, like the creative inventory")
  void tabs() {
    assertEquals(0, GunsmithLayout.tabX(GunsmithTab.ASSEMBLE));
    assertEquals(GunsmithLayout.TAB_STEP, GunsmithLayout.tabX(GunsmithTab.LOAD));
    assertTrue(GunsmithLayout.TAB_TOP < 0);
    assertTrue(
        GunsmithLayout.tabX(GunsmithTab.MODIFY) + GunsmithLayout.TAB_WIDTH <= GunsmithLayout.WIDTH);
  }

  @ParameterizedTest(name = "({0}, {1}) is over the preview: {2}")
  @CsvSource({
    "60, 38, true",
    "115, 73, true",
    "88, 56, true",
    "59, 50, false",
    "116, 50, false",
    "88, 37, false",
    "88, 74, false"
  })
  @DisplayName("the preview's tooltip area is exactly the preview window")
  void thePreviewAreaIsThePreviewWindow(final double x, final double y, final boolean over) {
    assertEquals(over, GunsmithLayout.inPreview(x, y));
  }
}
