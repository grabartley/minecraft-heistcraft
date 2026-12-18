package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.vault.heat.HeatSource;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class VaultCrimesTest {

  @Test
  @DisplayName("simply being somewhere public is no crime")
  void walkingAroundIsNoCrime() {
    assertEquals(Optional.empty(), VaultCrimes.of(false, false, false));
  }

  @Test
  @DisplayName("standing in a staff only area is trespassing")
  void trespassing() {
    assertEquals(Optional.of(HeatSource.TRESPASS), VaultCrimes.of(false, true, false));
  }

  @Test
  @DisplayName("a player in a uniform whose cover holds is not trespassing")
  void disguisedIsNotTrespassing() {
    assertEquals(Optional.empty(), VaultCrimes.of(false, true, true));
  }

  @Test
  @DisplayName("working a lock is the crime wherever it happens, disguised or not")
  void picking() {
    assertEquals(Optional.of(HeatSource.PICKING_SEEN), VaultCrimes.of(true, false, false));
    assertEquals(Optional.of(HeatSource.PICKING_SEEN), VaultCrimes.of(true, true, false));
    assertEquals(Optional.of(HeatSource.PICKING_SEEN), VaultCrimes.of(true, true, true));
  }
}
