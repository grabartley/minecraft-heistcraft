package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EnemyStrideTest {

  @Test
  @DisplayName("the run clip uses the run stride and everything else the walk stride")
  void limbs() {
    final EnemyStride stride = new EnemyStride(5.0f, 9.0f);
    assertEquals(9.0f, stride.limbs(EnemyClip.RUN));
    assertEquals(5.0f, stride.limbs(EnemyClip.WALK));
  }
}
