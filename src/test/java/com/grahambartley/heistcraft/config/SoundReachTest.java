package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SoundReachTest {

  @ParameterizedTest
  @CsvSource({"100,1.0", "50,0.5", "1,0.01"})
  @DisplayName("a volume percentage becomes the gain the sound is played at")
  void gainFollowsVolume(final int volume, final float gain) {
    assertEquals(gain, SoundReach.gainOf(volume), 1.0e-6f);
  }
}
