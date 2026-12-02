package com.grahambartley.heistcraft.client.sound;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SoundFalloffTest {

  @ParameterizedTest
  @CsvSource({
    "0.0,16,1.0",
    "4.0,16,0.75",
    "8.0,16,0.5",
    "12.0,16,0.25",
    "16.0,16,0.0",
    "40.0,16,0.0",
    "-1.0,16,1.0",
    "1.0,0,0.0"
  })
  @DisplayName("a sound fades evenly from full at its source to nothing at its radius")
  void fadesLinearlyToTheRadius(final double distance, final int radius, final float gain) {
    assertEquals(gain, SoundFalloff.gain(distance, radius), 1.0e-6f);
  }
}
