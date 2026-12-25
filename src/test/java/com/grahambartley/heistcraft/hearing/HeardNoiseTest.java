package com.grahambartley.heistcraft.hearing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HeardNoiseTest {

  private static final BlockPos HERE = new BlockPos(1, 2, 3);
  private static final BlockPos THERE = new BlockPos(9, 2, 3);

  @ParameterizedTest
  @CsvSource({"100, true", "299, true", "300, false", "900, false"})
  @DisplayName("a gunshot is fresh until the ticks asked about have passed")
  void gunshotsGoStale(final long now, final boolean fresh) {
    assertEquals(fresh, HeardNoise.gunshot(HERE, 100L).isGunshotWithin(now, 200));
  }

  @Test
  void aPlainNoiseIsNeverAGunshot() {
    assertFalse(HeardNoise.noise(HERE, 100L).isGunshotWithin(100L, 200));
  }

  @Test
  void aPlainNoiseInTheSameTickDoesNotHideTheGunshot() {
    final HeardNoise shot = HeardNoise.gunshot(HERE, 100L);
    assertSame(shot, shot.orShotAtOnce(HeardNoise.noise(THERE, 100L)));
  }

  @Test
  void aLaterNoiseReplacesAGunshot() {
    final HeardNoise later = HeardNoise.noise(THERE, 101L);
    assertSame(later, HeardNoise.gunshot(HERE, 100L).orShotAtOnce(later));
  }

  @Test
  void aNewGunshotReplacesTheLast() {
    final HeardNoise next = HeardNoise.gunshot(THERE, 100L);
    assertSame(next, HeardNoise.gunshot(HERE, 100L).orShotAtOnce(next));
    assertSame(next, HeardNoise.noise(HERE, 100L).orShotAtOnce(next));
  }

  @Test
  @DisplayName("a gunshot nobody could place is still a gunshot, only without a place to go to")
  void anUnplacedGunshot() {
    final HeardNoise shot = HeardNoise.gunshot(HERE, 100L);
    assertTrue(shot.placed());
    assertFalse(shot.unplaced().placed());
    assertTrue(shot.unplaced().isGunshotWithin(100L, 200));
  }

  @Test
  void anUnplacedGunshotDoesNotHideANoiseInTheSameTick() {
    final HeardNoise noise = HeardNoise.noise(THERE, 100L);
    assertSame(noise, HeardNoise.gunshot(HERE, 100L).unplaced().orShotAtOnce(noise));
  }
}
