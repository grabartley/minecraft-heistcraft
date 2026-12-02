package com.grahambartley.heistcraft.keyhole;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.config.SwitchConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class KeyholeUseDecisionTest {

  @ParameterizedTest(
      name = "bound {0}, key in hand {1}, has key {2}, sneaking {3}, pick {4}, pickable {5}")
  @CsvSource({
    "false,false,false,false,false,true,RATTLE",
    "false,false,false,false,true,true,RATTLE",
    "false,true,false,false,false,true,BIND",
    "false,true,false,true,false,true,BIND",
    "true,false,true,false,false,true,PULSE",
    "true,true,true,false,false,true,PULSE",
    "true,false,true,true,false,true,LATCH",
    "true,true,false,false,false,true,RATTLE",
    "true,false,false,true,false,true,RATTLE",
    "true,false,false,false,true,true,PICK",
    "true,false,false,false,true,false,UNPICKABLE",
    "true,false,true,false,true,true,PULSE"
  })
  @DisplayName("what a use does at a working switch")
  void decides(
      final boolean bound,
      final boolean heldKey,
      final boolean hasKey,
      final boolean sneaking,
      final boolean pick,
      final boolean pickable,
      final KeyholeOutcome expected) {
    assertEquals(
        expected,
        KeyholeUseDecision.decide(
            new KeyholeAttempt(bound, heldKey, hasKey, sneaking, pick, pickable),
            SwitchConfig.DEFAULT,
            true));
  }

  @ParameterizedTest(name = "enabled {0}, latch {1}, picking {2}, locks picking {3}")
  @CsvSource({
    "false,true,true,true,true,false,DISABLED",
    "true,false,true,true,true,false,PULSE",
    "true,true,false,true,false,true,RATTLE",
    "true,true,true,false,false,true,RATTLE"
  })
  @DisplayName("settings narrow what a switch does")
  void settingsNarrowIt(
      final boolean enabled,
      final boolean latch,
      final boolean picking,
      final boolean lockpicking,
      final boolean hasKey,
      final boolean pick,
      final KeyholeOutcome expected) {
    final SwitchConfig config =
        new SwitchConfig(enabled, SwitchConfig.DEFAULT_KEYHOLE_PULSE_TICKS, latch, picking);

    assertEquals(
        expected,
        KeyholeUseDecision.decide(
            new KeyholeAttempt(true, false, hasKey, true, pick, true), config, lockpicking));
  }
}
