package com.grahambartley.heistcraft.gate;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.frame.RefusalReason;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GateLeverPullDecisionTest {

  @Test
  @DisplayName("a linked lever on a standing gate is free to move it")
  void movesAStandingGate() {
    assertEquals(Optional.empty(), GateLeverPullDecision.refusalFor(true, true, true, true));
  }

  @ParameterizedTest(name = "{4}")
  @CsvSource({
    "false,true,true,true,GATE_LEVERS_DISABLED",
    "true,false,false,false,GATE_LEVER_UNLINKED",
    "true,true,false,false,GATE_NOT_LOADED",
    "true,true,true,false,GATE_MISSING"
  })
  @DisplayName("each reason a lever does nothing has its own message")
  void refuses(
      final boolean enabled,
      final boolean linked,
      final boolean loaded,
      final boolean standing,
      final RefusalReason expected) {
    assertEquals(
        Optional.of(expected), GateLeverPullDecision.refusalFor(enabled, linked, loaded, standing));
  }
}
