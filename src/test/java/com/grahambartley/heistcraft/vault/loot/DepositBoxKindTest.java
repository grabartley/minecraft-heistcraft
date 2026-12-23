package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DepositBoxKindTest {

  @ParameterizedTest
  @CsvSource({
    "ORDINARY,true",
    "TOP,true",
    "BONUS,true",
    "LOCKER,true",
    "CREW,false",
    "RESCUE,false"
  })
  @DisplayName("deposit boxes and lockers are cut by crew size, and crew and rescue boxes are not")
  void sharing(final DepositBoxKind kind, final boolean shared) {
    assertEquals(shared, kind.isShared());
  }
}
