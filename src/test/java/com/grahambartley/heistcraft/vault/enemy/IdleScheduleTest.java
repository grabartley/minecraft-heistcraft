package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class IdleScheduleTest {

  @ParameterizedTest
  @ValueSource(ints = {0, 7, 1234, -3})
  void aGestureFillsItsSlotOncePerPeriod(final int seed) {
    int gesturing = 0;
    for (int age = 0; age < IdleSchedule.PERIOD_TICKS; age++) {
      if (IdleSchedule.gesture(age, seed).isPresent()) {
        gesturing++;
      }
    }
    assertEquals(IdleSchedule.GESTURE_TICKS, gesturing);
  }

  @Test
  void bothGesturesTakeTurns() {
    final Set<EnemyClip> seen = EnumSet.noneOf(EnemyClip.class);
    for (int age = 0; age < IdleSchedule.PERIOD_TICKS * 2; age++) {
      IdleSchedule.gesture(age, 3).ifPresent(seen::add);
    }
    assertEquals(EnumSet.of(EnemyClip.IDLE_ONE, EnemyClip.IDLE_TWO), seen);
  }

  @Test
  void neighboursDoNotGestureInStep() {
    final Optional<EnemyClip> first = IdleSchedule.gesture(0, 0);
    assertTrue(first.isPresent());
    assertTrue(IdleSchedule.gesture(0, 2).isEmpty());
  }
}
