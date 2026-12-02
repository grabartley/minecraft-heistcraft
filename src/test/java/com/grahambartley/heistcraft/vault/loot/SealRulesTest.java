package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.vault.VaultType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SealRulesTest {

  @ParameterizedTest
  @CsvSource({
    "DEEP_RESERVE,true,true",
    "DEEP_RESERVE,false,true",
    "BANK,true,false",
    "BANK,false,true",
    "MINT,false,false"
  })
  void aSealComesFromAReserveOrFromTheBankWhenReservesAreOff(
      final VaultType type, final boolean reserves, final boolean due) {
    assertEquals(due, SealRules.due(type, reserves));
  }
}
