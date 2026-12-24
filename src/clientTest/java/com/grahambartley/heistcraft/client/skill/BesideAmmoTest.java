package com.grahambartley.heistcraft.client.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.shared.skills.client.api.PowerBarSpace;
import com.grahambartley.shared.skills.client.api.PowerBarSpot;
import java.awt.Rectangle;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BesideAmmoTest {

  private static final int SLOTS = 5;
  private static final int SLOT = 22;
  private static final int PAGE_SIGN = 10;

  @ParameterizedTest
  @CsvSource({
    "1920, 1080, false, false, 1119, 1058, true",
    "960, 540, false, true, 663, 518, true",
    "640, 360, true, false, 508, 338, true",
    "480, 270, false, false, 337, 207, true",
    "427, 240, false, false, 310, 177, true",
    "320, 240, false, false, 296, 89, false"
  })
  @DisplayName("the bar sits past the ammo count, then above it, then in a column over it")
  void spot(
      final int width,
      final int height,
      final boolean offHand,
      final boolean indicator,
      final int x,
      final int y,
      final boolean across) {
    assertEquals(
        new PowerBarSpot(x, y, across),
        new BesideAmmo().in(new PowerBarSpace(width, height, SLOTS, offHand, indicator)));
  }

  @Test
  @DisplayName("at any window size the bar is on screen and clear of everything by the hotbar")
  void clearOfEverything() {
    for (int width = 320; width <= 1920; width++) {
      for (final int height : new int[] {240, 270, 360, 540, 1080}) {
        assertClear(new PowerBarSpace(width, height, SLOTS, false, false));
        assertClear(new PowerBarSpace(width, height, SLOTS, false, true));
        assertClear(new PowerBarSpace(width, height, SLOTS, true, false));
      }
    }
  }

  private static void assertClear(final PowerBarSpace space) {
    final PowerBarSpot spot = new BesideAmmo().in(space);
    final Rectangle bar =
        IntStream.range(0, SLOTS)
            .mapToObj(slot -> new Rectangle(spot.slotX(slot), spot.slotY(slot), SLOT, SLOT))
            .reduce(Rectangle::union)
            .orElseThrow();
    bar.add(new Rectangle(bar.x, bar.y - PAGE_SIGN, SLOT, PAGE_SIGN));
    assertTrue(new Rectangle(space.width(), space.height()).contains(bar), space + " " + bar);
    besideTheHotbar(space)
        .forEach(taken -> assertFalse(taken.intersects(bar), space + " " + bar + " " + taken));
  }

  private static List<Rectangle> besideTheHotbar(final PowerBarSpace space) {
    final int centre = space.width() / 2;
    final int bottom = space.height();
    final Rectangle hotbar = new Rectangle(centre - 91, bottom - 22, 182, 22);
    final Rectangle offHandSlot = new Rectangle(centre + 91, bottom - 23, 29, 24);
    final Rectangle bells =
        new Rectangle(centre + 97, bottom - (space.offHandOnRight() ? 35 : 16), 29, 9);
    final Rectangle indicator = new Rectangle(centre + 97, bottom - 20, 18, 18);
    return Stream.concat(
            Stream.of(hotbar, bells, counter(space)),
            space.offHandOnRight()
                ? Stream.of(offHandSlot)
                : space.indicatorOnRight() ? Stream.of(indicator) : Stream.empty())
        .toList();
  }

  private static Rectangle counter(final PowerBarSpace space) {
    final int taken = space.offHandOnRight() ? 29 : space.indicatorOnRight() ? 24 : 0;
    final int left = space.width() / 2 + 97 + taken;
    return new Rectangle(left, space.height() - 37, Math.min(56, space.width() - left - 2), 37);
  }
}
