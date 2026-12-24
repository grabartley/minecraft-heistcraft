package com.grahambartley.heistcraft.time;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WorldStopwatchTest {

  @ParameterizedTest
  @CsvSource({"20,20,20", "20,0,20", "20,11000,11000", "20,-5000,20", "-3,-9,0"})
  @DisplayName("a skipped night counts, and turning the clock back never does")
  void timePassed(final long world, final long day, final long passed) {
    final WorldStopwatch watch = new WorldStopwatch();
    watch.lap(50000L, 60000L);
    assertEquals(passed, watch.lap(50000L + world, 60000L + day));
  }

  @Test
  @DisplayName("the first lap, and the first after a reset, count nothing")
  void firstLap() {
    final WorldStopwatch watch = new WorldStopwatch();
    assertEquals(0L, watch.lap(500L, 500L));
    assertEquals(20L, watch.lap(520L, 520L));
    watch.reset();
    assertEquals(0L, watch.lap(9000L, 9000L));
  }
}
