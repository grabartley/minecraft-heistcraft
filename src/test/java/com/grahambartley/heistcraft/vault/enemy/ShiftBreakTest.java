package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ShiftBreakTest {

  private static final long STARTED = 5000L;

  @ParameterizedTest(name = "{0} ticks in: {1}")
  @CsvSource({
    "0, WALK_OFF",
    "199, WALK_OFF",
    "200, EMPTY",
    "399, EMPTY",
    "400, WALK_BACK",
    "599, WALK_BACK",
    "5000, WALK_BACK"
  })
  @DisplayName("a guard walks off for 10 seconds, stays away for 10 and then walks back")
  void phases(final long elapsed, final ShiftBreak.Phase expected) {
    assertEquals(expected, new ShiftBreak(STARTED).at(STARTED + elapsed));
  }

  @ParameterizedTest(name = "{0} ticks in: {1}")
  @CsvSource({"0, false", "599, false", "600, true", "601, true"})
  @DisplayName("a shift change is over after 30 seconds")
  void isOver(final long elapsed, final boolean over) {
    assertEquals(over, new ShiftBreak(STARTED).isOver(STARTED + elapsed));
  }

  @ParameterizedTest(name = "cut short {0} ticks in, then {1} ticks later")
  @CsvSource({
    "0, 0, false",
    "100, 199, false",
    "100, 200, true",
    "350, 200, true",
    "500, 100, true"
  })
  @DisplayName("a guard cut short walks back at once and gets 10 seconds at most to do it")
  void cutShort(final long elapsed, final long later, final boolean over) {
    final long now = STARTED + elapsed;
    final ShiftBreak cut = new ShiftBreak(STARTED).cutShort(now);
    assertEquals(ShiftBreak.Phase.WALK_BACK, cut.at(now));
    assertEquals(over, cut.isOver(now + later));
  }
}
