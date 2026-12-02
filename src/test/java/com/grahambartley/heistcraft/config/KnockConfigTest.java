package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class KnockConfigTest {

  @Test
  @DisplayName("knocking is on by default, heard across a room, at full volume")
  void documentedDefaults() {
    assertTrue(KnockConfig.DEFAULT.enabled());
    assertEquals(16, KnockConfig.DEFAULT.radius());
    assertEquals(100, KnockConfig.DEFAULT.volume());
  }

  @ParameterizedTest
  @CsvSource({"0,1", "-5,1", "1,1", "64,64", "65,64", "1000,64"})
  @DisplayName("a radius outside the supported range is pulled back into it")
  void radiusIsClamped(final int requested, final int expected) {
    assertEquals(expected, new KnockConfig(true, requested, 50).radius());
  }

  @ParameterizedTest
  @CsvSource({"0,1", "-1,1", "1,1", "100,100", "101,100"})
  @DisplayName("a volume outside one to a hundred percent is pulled back into it")
  void volumeIsClamped(final int requested, final int expected) {
    assertEquals(expected, new KnockConfig(true, 16, requested).volume());
  }

  @Test
  @DisplayName("each wither changes only its own field")
  void withersChangeOneFieldEach() {
    final KnockConfig original = new KnockConfig(true, 10, 40);

    assertFalse(original.withEnabled(false).enabled());
    assertEquals(new KnockConfig(false, 10, 40), original.withEnabled(false));
    assertEquals(new KnockConfig(true, 20, 40), original.withRadius(20));
    assertEquals(new KnockConfig(true, 10, 70), original.withVolume(70));
  }
}
