package com.grahambartley.heistcraft.vault.site;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HeistClockTest {

  @Test
  @DisplayName("a clock counts the time its player is online")
  void counts() {
    final HeistClock clock =
        HeistClock.started(100L, true).countedTo(120L, true).countedTo(160L, true);

    assertEquals(60L, clock.ticks());
    assertTrue(clock.running());
  }

  @Test
  @DisplayName("time away is not counted, and a clock goes on from where it was")
  void pauses() {
    final HeistClock away = HeistClock.started(100L, true).pausedAt(130L);
    assertEquals(30L, away.ticks());
    assertFalse(away.running());
    assertSame(away, away.pausedAt(400L));
    assertSame(away, away.countedTo(400L, false));

    final HeistClock back = away.countedTo(500L, true);
    assertEquals(30L, back.ticks());
    assertEquals(50L, back.countedTo(520L, true).ticks());
  }

  @Test
  @DisplayName("a clock started for a player who is offline waits for them")
  void startsOffline() {
    final HeistClock clock = HeistClock.started(100L, false);

    assertFalse(clock.running());
    assertEquals(10L, clock.countedTo(300L, true).countedTo(310L, true).ticks());
  }

  @Test
  @DisplayName("a player found offline stops counting from the last time they were seen")
  void foundOffline() {
    final HeistClock clock =
        HeistClock.started(100L, true).countedTo(120L, true).countedTo(140L, false);

    assertEquals(20L, clock.ticks());
    assertFalse(clock.running());
  }

  @Test
  @DisplayName("a stopped clock never runs again")
  void stops() {
    final HeistClock stopped = HeistClock.started(100L, true).stoppedAt(150L);

    assertEquals(50L, stopped.ticks());
    assertFalse(stopped.running());
    assertSame(stopped, stopped.stoppedAt(900L));
    assertSame(stopped, stopped.countedTo(900L, true));
  }

  @Test
  @DisplayName("world time set backwards never takes time off the clock")
  void backwards() {
    assertEquals(0L, HeistClock.started(100L, true).countedTo(20L, true).ticks());
  }

  @Test
  @DisplayName("only a running clock marks an alarm or blown cover, and it keeps the mark")
  void marks() {
    final HeistClock running = HeistClock.started(0L, true);
    final HeistClock paused = running.pausedAt(5L);
    assertTrue(running.withAlarm().stoppedAt(9L).alarmed());
    assertTrue(running.withCoverBlown().pausedAt(9L).coverBlown());
    assertFalse(paused.withAlarm().alarmed());
    assertFalse(paused.withCoverBlown().coverBlown());
    assertFalse(running.stoppedAt(9L).withAlarm().alarmed());
  }

  @Test
  @DisplayName("a clock survives being saved")
  void codec() {
    final HeistClock clock =
        HeistClock.started(3L, true).withAlarm().withCoverBlown().withPrizeTaken().stoppedAt(9L);

    assertEquals(
        clock,
        HeistClock.CODEC
            .parse(
                JsonOps.INSTANCE,
                HeistClock.CODEC.encodeStart(JsonOps.INSTANCE, clock).getOrThrow())
            .getOrThrow());
  }
}
