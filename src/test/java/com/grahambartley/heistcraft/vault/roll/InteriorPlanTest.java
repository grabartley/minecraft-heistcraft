package com.grahambartley.heistcraft.vault.roll;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class InteriorPlanTest {

  @Test
  @DisplayName("a plan with no sockets is empty")
  void isEmpty() {
    assertTrue(new InteriorPlan(List.of(), 4).isEmpty());
    assertFalse(new InteriorPlan(List.of(new InteriorSocket("p", "g", List.of())), 4).isEmpty());
  }
}
