package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DoorbellConfigTest {

  @Test
  @DisplayName("doorbells are on by default, carry further than a knock, and rest two seconds")
  void documentedDefaults() {
    assertTrue(DoorbellConfig.DEFAULT.enabled());
    assertEquals(24, DoorbellConfig.DEFAULT.radius());
    assertEquals(80, DoorbellConfig.DEFAULT.volume());
    assertEquals(40, DoorbellConfig.DEFAULT.cooldownTicks());
  }

  @ParameterizedTest
  @CsvSource({"-1,0", "0,0", "20,20", "1200,1200", "1201,1200"})
  @DisplayName("a cooldown outside zero to a minute is pulled back into it")
  void cooldownIsClamped(final int requested, final int expected) {
    assertEquals(expected, new DoorbellConfig(true, 24, 80, requested).cooldownTicks());
  }

  @ParameterizedTest
  @CsvSource({"0,1", "70,64"})
  @DisplayName("the radius shares the knock's supported range")
  void radiusIsClamped(final int requested, final int expected) {
    assertEquals(expected, new DoorbellConfig(true, requested, 80, 40).radius());
  }

  @ParameterizedTest
  @CsvSource({"0,1", "150,100"})
  @DisplayName("the volume shares the knock's supported range")
  void volumeIsClamped(final int requested, final int expected) {
    assertEquals(expected, new DoorbellConfig(true, 24, requested, 40).volume());
  }

  @Test
  @DisplayName("each wither changes only its own field")
  void withersChangeOneFieldEach() {
    final DoorbellConfig original = new DoorbellConfig(true, 10, 40, 60);

    assertEquals(new DoorbellConfig(false, 10, 40, 60), original.withEnabled(false));
    assertEquals(new DoorbellConfig(true, 20, 40, 60), original.withRadius(20));
    assertEquals(new DoorbellConfig(true, 10, 70, 60), original.withVolume(70));
    assertEquals(new DoorbellConfig(true, 10, 40, 5), original.withCooldownTicks(5));
  }
}
