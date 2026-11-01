package com.grahambartley.moredoors.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultApproachTest {

  @ParameterizedTest(name = "{0} away, rock {1}, ground {2}: {3}")
  @DisplayName("each column cuts up through rock, builds down to low ground, or is left alone")
  @CsvSource({
    "1, true, 64, CUT_UP",
    "3, false, 60, BUILD_DOWN",
    "3, false, 62, NONE",
    "3, false, 50, BUILD_DOWN",
    "5, false, 59, NONE"
  })
  void stepsFollowTheGround(
      final int away, final boolean rock, final int ground, final VaultApproach.Step step) {
    assertEquals(step, VaultApproach.stepAt(away, 64, rock, ground));
  }
}
