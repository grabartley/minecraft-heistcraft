package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EnemyAnimationsTest {

  private static final EnemyCues WINDING =
      new EnemyCues(false, false, true, false, false, false, false);
  private static final EnemyCues STANDING =
      new EnemyCues(false, false, false, false, false, false, false);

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
}
