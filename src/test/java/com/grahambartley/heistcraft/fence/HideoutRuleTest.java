package com.grahambartley.heistcraft.fence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class HideoutRuleTest {

  private static final int SPACING = 544;
  private static final int SIDE = 200;

  @ParameterizedTest
  @CsvSource({"true,true,true", "false,true,false", "true,false,false", "false,false,false"})
  @DisplayName("hideouts need both vaults and the Fence on")
  void needsBothSwitches(final boolean vaults, final boolean fence, final boolean expected) {
    assertEquals(expected, HideoutRule.enabled(vaults, fence));
  }

  @Test
  @DisplayName("the roll covers no village at 0 and every village at 100")
  void rollEnds() {
    assertFalse(HideoutRule.rolls(0, 16, -32));
    assertTrue(HideoutRule.rolls(100, 16, -32));
  }

  @ParameterizedTest
  @ValueSource(ints = {33, 50, 75})
  @DisplayName("the roll lands near the chance across a grid of villages")
  void rollMatchesTheChance(final int chance) {
    int hits = 0;
    for (int x = 0; x < SIDE; x++) {
      for (int z = 0; z < SIDE; z++) {
        if (HideoutRule.rolls(chance, x * SPACING - 7, z * SPACING + 3)) {
          hits++;
        }
      }
    }
    assertEquals(chance / 100.0, hits / (double) (SIDE * SIDE), 0.03);
  }
}
