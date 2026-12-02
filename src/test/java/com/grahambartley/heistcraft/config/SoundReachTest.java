package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SoundReachTest {

  @ParameterizedTest
  @CsvSource({"-10,1", "0,1", "1,1", "32,32", "64,64", "65,64"})
  @DisplayName("a radius is held between one block and sixty four")
  void radiusIsClamped(final int requested, final int expected) {
    assertEquals(expected, SoundReach.clampRadius(requested));
  }

  @ParameterizedTest
  @CsvSource({"-10,1", "0,1", "1,1", "50,50", "100,100", "101,100"})
  @DisplayName("a volume is held between one percent and a hundred")
  void volumeIsClamped(final int requested, final int expected) {
    assertEquals(expected, SoundReach.clampVolume(requested));
  }

  @ParameterizedTest
  @CsvSource({"100,1.0", "50,0.5", "1,0.01", "0,0.01", "250,1.0"})
  @DisplayName("a volume percentage becomes the gain the sound is played at")
  void gainFollowsVolume(final int volume, final float gain) {
    assertEquals(gain, SoundReach.gainOf(volume), 1.0e-6f);
  }
}
