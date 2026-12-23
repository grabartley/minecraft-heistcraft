package com.grahambartley.heistcraft.vault.bag;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BurdenTest {

  @ParameterizedTest
  @CsvSource({"0,NONE", "50,NONE", "51,SLOWED", "80,SLOWED", "81,DRAGGED", "200,DRAGGED"})
  @DisplayName("over 50 weight slows a player and over 80 drags them down")
  void burdenFollowsTheWeight(final int weight, final Burden burden) {
    assertEquals(burden, Burden.of(weight));
  }

  @Test
  void speedLost() {
    assertEquals(0.0, Burden.NONE.speedLost());
    assertEquals(-0.10, Burden.SLOWED.speedLost());
    assertEquals(-0.25, Burden.DRAGGED.speedLost());
  }
}
