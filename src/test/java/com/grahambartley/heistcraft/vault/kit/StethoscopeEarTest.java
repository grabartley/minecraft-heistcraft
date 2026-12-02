package com.grahambartley.heistcraft.vault.kit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class StethoscopeEarTest {

  private static final UUID LISTENER = UUID.randomUUID();
  private static final UUID OTHER = UUID.randomUUID();
  private static final int SWEET = 60;

  private static Stream<Arguments> moves() {
    return Stream.of(
        Arguments.of(170, 120, true),
        Arguments.of(0, 30, true),
        Arguments.of(120, 170, false),
        Arguments.of(50, 70, false),
        Arguments.of(50, 75, false),
        Arguments.of(40, 40, false));
  }

  @ParameterizedTest(name = "{0} to {1}")
  @MethodSource("moves")
  @DisplayName("a click means strictly nearer than the last sample")
  void clicksOnlyWhenNearer(final int from, final int to, final boolean expected) {
    final StethoscopeEar ear = new StethoscopeEar();
    ear.hears(LISTENER, SWEET, from, 0L);
    assertEquals(expected, ear.hears(LISTENER, SWEET, to, StethoscopeEar.GAP_TICKS));
  }

  @Test
  @DisplayName("the first sample of a puzzle has nothing to compare with")
  void firstSampleIsSilent() {
    assertFalse(new StethoscopeEar().hears(LISTENER, SWEET, SWEET, 0L));
  }

  @Test
  @DisplayName("samples closer together than the gap are not heard")
  void rateLimited() {
    final StethoscopeEar ear = new StethoscopeEar();
    ear.hears(LISTENER, SWEET, 170, 0L);
    assertFalse(ear.hears(LISTENER, SWEET, 120, StethoscopeEar.GAP_TICKS - 1L));
    assertTrue(ear.hears(LISTENER, SWEET, 120, StethoscopeEar.GAP_TICKS));
  }

  @Test
  @DisplayName("a new puzzle starts over")
  void newPuzzleForgets() {
    final StethoscopeEar ear = new StethoscopeEar();
    ear.hears(LISTENER, SWEET, 170, 0L);
    assertFalse(ear.hears(LISTENER, SWEET + 5, 120, 1L));
  }

  @Test
  @DisplayName("two pickers never share a sample")
  void twoListeners() {
    final StethoscopeEar ear = new StethoscopeEar();
    ear.hears(LISTENER, SWEET, 170, 0L);
    assertFalse(ear.hears(OTHER, SWEET, 120, StethoscopeEar.GAP_TICKS));
  }
}
