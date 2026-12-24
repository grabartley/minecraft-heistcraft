package com.grahambartley.heistcraft.village.theft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GrudgeTest {

  private static final long DAY = 24000L;
  private static final int FADE = 20;

  private static Grudge of(final int value) {
    return Grudge.NONE.plus(value);
  }

  @Test
  @DisplayName("a chest adds 25, and four of them bring the golems")
  void chests() {
    Grudge grudge = Grudge.NONE;
    for (int chest = 1; chest <= 4; chest++) {
      assertFalse(grudge.angersGolems());
      grudge = grudge.plus(Grudge.FOR_A_CHEST);
      assertEquals(25 * chest, grudge.value());
    }
    assertTrue(grudge.angersGolems());
  }

  @Test
  @DisplayName("a grudge never passes 200")
  void most() {
    assertEquals(200, of(190).plus(25).value());
  }

  @ParameterizedTest
  @CsvSource({
    "25,1,5",
    "25,2,0",
    "100,1,80",
    "100,4,20",
    "100,5,0",
    "125,1,105",
    "125,2,85",
    "125,6,5",
    "125,7,0",
    "200,9,20",
    "200,10,0",
    "200,900000,0"
  })
  @DisplayName("a grudge falls by the setting each day")
  void fades(final int value, final long days, final int left) {
    assertEquals(left, of(value).passed(days * DAY, FADE).value());
  }

  @Test
  @DisplayName("short waits add up to a day, and a new theft does not start the day again")
  void waitsAddUp() {
    final Grudge nearly = of(25).passed(DAY - 1, FADE);
    assertEquals(25, nearly.value());
    assertEquals(30, nearly.plus(25).passed(1, FADE).value());
  }

  @Test
  @DisplayName("golems are news again only once the grudge has dropped below what angers them")
  void toldAgain() {
    final Grudge told = of(150).withGolemsTold();
    assertTrue(told.passed(DAY - 1, FADE).golemsTold());
    assertTrue(told.passed(2 * DAY, FADE).golemsTold());
    assertFalse(told.passed(3 * DAY, FADE).golemsTold());
  }

  @Test
  @DisplayName("a grudge at 0 is forgiven")
  void forgiven() {
    assertFalse(of(1).isForgiven());
    assertTrue(of(20).passed(DAY, FADE).isForgiven());
  }

  @Test
  @DisplayName("time is not counted on a forgiven grudge, so the next theft gets a whole day")
  void forgivenWaitsForNothing() {
    final Grudge later = Grudge.NONE.passed(DAY - 1, FADE);
    assertEquals(Grudge.NONE, later);
    assertEquals(25, later.plus(25).passed(DAY - 1, FADE).value());
  }
}
