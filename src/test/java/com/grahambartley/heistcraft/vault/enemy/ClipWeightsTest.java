package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ClipWeightsTest {

  private static final float CLOSE = 0.0001f;
  private static final Set<EnemyClip> WALKING = EnumSet.of(EnemyClip.WALK);
  private static final Set<EnemyClip> NOTHING = EnumSet.noneOf(EnemyClip.class);

  private static void tick(final ClipWeights weights, final Set<EnemyClip> playing, final int n) {
    for (int i = 0; i < n; i++) {
      weights.tick(playing);
    }
  }

  @Test
  void aPlayingClipRisesToFull() {
    final ClipWeights weights = new ClipWeights();
    tick(weights, WALKING, 4);
    assertEquals(1.0f, weights.at(EnemyClip.WALK, 1.0f), CLOSE);
  }

  @Test
  void aPartialTickLandsBetweenTwoTicks() {
    final ClipWeights weights = new ClipWeights();
    weights.tick(WALKING);
    assertEquals(0.17f, weights.at(EnemyClip.WALK, 0.5f), CLOSE);
  }

  @Test
  void aStoppedClipFadesToSilence() {
    final ClipWeights weights = new ClipWeights();
    tick(weights, WALKING, 4);
    weights.tick(NOTHING);
    assertFalse(weights.isSilent(EnemyClip.WALK));
    tick(weights, NOTHING, 4);
    assertTrue(weights.isSilent(EnemyClip.WALK));
  }

  @Test
  void aGuardGetsUpSlowerThanAClipFades() {
    final ClipWeights weights = new ClipWeights();
    weights.settle(EnumSet.of(EnemyClip.SLEEPING));
    tick(weights, WALKING, 5);
    assertEquals(0.5f, weights.at(EnemyClip.SLEEPING, 1.0f), CLOSE);
    assertEquals(1.0f, weights.at(EnemyClip.WALK, 1.0f), CLOSE);
  }
}
