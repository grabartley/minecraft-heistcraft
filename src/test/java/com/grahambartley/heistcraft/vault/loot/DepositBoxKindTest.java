package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DepositBoxKindTest {

  @ParameterizedTest
  @CsvSource({
    "ORDINARY,true,true",
    "TOP,true,true",
    "BONUS,true,true",
    "LOCKER,true,false",
    "CREW,false,false",
    "RESCUE,false,false"
  })
  @DisplayName(
      "deposit boxes and lockers are cut by crew size, and only deposit boxes make you wait")
  void sharing(final DepositBoxKind kind, final boolean shared, final boolean waits) {
    assertEquals(shared, kind.isShared());
    assertEquals(waits, kind.waitsForShare());
  }
}
