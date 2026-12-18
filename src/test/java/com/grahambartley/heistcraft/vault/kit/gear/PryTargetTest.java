package com.grahambartley.heistcraft.vault.kit.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PryTargetTest {

  @Test
  @DisplayName("a block tagged as a grate is a grate, even if it is also tagged as a crate")
  void grateWins() {
    assertEquals(Optional.of(PryTarget.SEWER_GRATE), PryTarget.of(true, false));
    assertEquals(Optional.of(PryTarget.SEWER_GRATE), PryTarget.of(true, true));
  }

  @Test
  @DisplayName("a crate is a crate, and an untagged block cannot be pried")
  void crateOrNothing() {
    assertEquals(Optional.of(PryTarget.SUPPLY_CRATE), PryTarget.of(false, true));
    assertEquals(Optional.empty(), PryTarget.of(false, false));
  }
}
