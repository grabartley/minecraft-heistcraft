package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class EnemyClipTest {

  @ParameterizedTest
  @EnumSource(EnemyClip.class)
  void everyClipIsFoundByItsFileName(final EnemyClip clip) {
    assertEquals(clip, EnemyClip.named(clip.clipName()));
  }

  @Test
  void anUnknownNameIsRefused() {
    assertThrows(IllegalArgumentException.class, () -> EnemyClip.named("cartwheel"));
  }
}
