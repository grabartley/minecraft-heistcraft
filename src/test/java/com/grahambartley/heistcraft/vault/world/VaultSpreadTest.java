package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultSpreadTest {

  @ParameterizedTest
  @CsvSource({"66,100,100,66", "66,200,100,132", "66,200,200,264", "66,25,100,16", "1,25,25,1"})
  @DisplayName("spread stacks both percentages and never reaches zero")
  void scaled(final int chunks, final int global, final int own, final int expected) {
    assertEquals(expected, VaultSpread.scaled(chunks, global, own));
  }

  @ParameterizedTest
  @CsvSource({"66,22,22", "20,22,19", "5,-1,0"})
  @DisplayName("separation always stays under spacing")
  void separation(final int spacing, final int separation, final int expected) {
    assertEquals(expected, VaultSpread.separation(spacing, separation));
  }
}
