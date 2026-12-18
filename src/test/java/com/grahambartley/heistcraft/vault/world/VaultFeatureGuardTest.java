package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultFeatureGuardTest {

  @ParameterizedTest
  @CsvSource({
    "10,4,false,true",
    "10,10,false,true",
    "4,9,false,true",
    "10,4,true,true",
    "10,10,true,false",
    "4,9,true,false"
  })
  @DisplayName(
      "a vault keeps its blocks from a neighbour's features always, and from its own chunk's"
          + " features only when they come before its step")
  void vaultKeeps(
      final int vaultStep,
      final int featureStep,
      final boolean inDecoratingChunk,
      final boolean expected) {
    assertEquals(expected, VaultFeatureGuard.vaultKeeps(vaultStep, featureStep, inDecoratingChunk));
  }
}
