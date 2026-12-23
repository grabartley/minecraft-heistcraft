package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BoxLockTest {

  @ParameterizedTest
  @CsvSource({"GOLD,GOLD", "COPPER,COPPER", "IRON,IRON", "DIAMOND,DIAMOND", "NETHERITE,DIAMOND"})
  @DisplayName(
      "a box takes the lock of a metal, and netherite drops to diamond so it can be picked")
  void takesALockOfAMetal(final LockMetal metal, final BoxLock expected) {
    assertEquals(expected, BoxLock.of(metal));
  }

  @ParameterizedTest
  @CsvSource({"NONE,NONE", "GOLD,COPPER", "COPPER,IRON", "IRON,DIAMOND", "DIAMOND,DIAMOND"})
  @DisplayName("a harder lock is the next pickable tier up")
  void aHarderLockIsOneTierUp(final BoxLock lock, final BoxLock expected) {
    assertEquals(expected, lock.harder());
  }

  @Test
  @DisplayName("only a real lock has a metal to pick")
  void onlyARealLockHasAMetal() {
    assertEquals(Optional.empty(), BoxLock.NONE.metal());
    assertEquals(Optional.empty(), BoxLock.TWIN.metal());
    assertEquals(Optional.of(LockMetal.IRON), BoxLock.IRON.metal());
  }

  @Test
  @DisplayName("each tier names itself in lower case for the block state")
  void namesItselfForTheBlockState() {
    assertEquals("diamond", BoxLock.DIAMOND.asString());
    assertEquals("none", BoxLock.NONE.asString());
  }
}
