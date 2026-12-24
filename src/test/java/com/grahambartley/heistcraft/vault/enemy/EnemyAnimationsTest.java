package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.body.BodyState;
import org.junit.jupiter.api.Test;

class EnemyAnimationsTest {

  private static final EnemyCues WINDING =
      new EnemyCues(BodyState.UP, false, false, true, false, false, false, false, false);
  private static final EnemyCues STANDING =
      new EnemyCues(BodyState.UP, false, false, false, false, false, false, false, false);
  private static final EnemyCues ASLEEP =
      new EnemyCues(BodyState.ASLEEP, false, false, false, false, false, false, false, false);
  private static final EnemyCues CARRIED =
      new EnemyCues(BodyState.ASLEEP, true, false, false, false, false, false, false, false);

  @Test
  void aCueStartsItsClipAndSilenceStopsIt() {
    final EnemyAnimations animations = new EnemyAnimations();
    animations.tick(0, 0, WINDING);
    assertTrue(animations.state(EnemyClip.WINDUP).isRunning());
    for (int age = 1; age < 8; age++) {
      animations.tick(age, 0, STANDING);
    }
    assertFalse(animations.state(EnemyClip.WINDUP).isRunning());
  }

  @Test
  void aCueThatReturnsMidFadeRestartsItsClip() {
    final EnemyAnimations animations = new EnemyAnimations();
    animations.tick(0, 0, WINDING);
    animations.state(EnemyClip.WINDUP).update(20.0f, 1.0f);
    animations.tick(20, 0, STANDING);
    animations.tick(21, 0, WINDING);
    animations.state(EnemyClip.WINDUP).update(21.0f, 1.0f);
    assertTrue(animations.state(EnemyClip.WINDUP).getTimeRunning() < 100L);
  }

  @Test
  void aPlayingClipCountsTicksFromItsStart() {
    final EnemyAnimations animations = new EnemyAnimations();
    animations.tick(0, 0, WINDING);
    assertEquals(0, animations.running(0).get(EnemyClip.WINDUP));
    animations.tick(1, 0, WINDING);
    assertEquals(1, animations.running(1).get(EnemyClip.WINDUP));
  }

  private static long playedMillis(final EnemyAnimations animations, final int age) {
    animations.state(EnemyClip.SLEEPING).update(age, 1.0f);
    return animations.state(EnemyClip.SLEEPING).getTimeRunning();
  }

  @Test
  void aGuardWhoDropsOffPlaysTheFallFromItsStart() {
    final EnemyAnimations animations = new EnemyAnimations();
    animations.tick(0, 0, STANDING);
    animations.tick(1, 0, ASLEEP);
    assertEquals(0L, playedMillis(animations, 1));
    assertTrue(animations.running(1).containsKey(EnemyClip.SLEEPING));
  }

  @Test
  void aGuardFirstSeenAsleepIsAlreadyDown() {
    final EnemyAnimations animations = new EnemyAnimations();
    animations.tick(5, 0, ASLEEP);
    assertEquals(1.0f, animations.weight(EnemyClip.SLEEPING, 0.0f));
    assertTrue(playedMillis(animations, 5) >= 5_000L);
    assertTrue(animations.running(5).isEmpty());
  }

  @Test
  void aBodyPutDownDoesNotFallAgain() {
    final EnemyAnimations animations = new EnemyAnimations();
    animations.tick(0, 0, STANDING);
    animations.tick(1, 0, CARRIED);
    animations.tick(2, 0, ASLEEP);
    assertTrue(playedMillis(animations, 2) >= 5_000L);
    assertTrue(animations.running(2).isEmpty());
  }
}
