package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LevelMetalTest {

  private static final List<LevelMetal.Door> BANK =
      List.of(
          new LevelMetal.Door(0, 60, 0, LockMetal.GOLD),
          new LevelMetal.Door(20, 48, 0, LockMetal.IRON),
          new LevelMetal.Door(0, 36, 20, LockMetal.DIAMOND));

  @ParameterizedTest
  @CsvSource({"0,61,10,GOLD", "0,50,0,IRON", "20,38,20,DIAMOND", "0,63,0,GOLD"})
  void aBoxTakesTheMetalOfTheDoorOnItsOwnFloor(
      final int x, final int y, final int z, final LockMetal metal) {
    assertEquals(metal, LevelMetal.of(x, y, z, BANK).orElseThrow());
  }

  @Test
  void theSameFloorBreaksTiesByDistanceAcrossIt() {
    final List<LevelMetal.Door> doors =
        List.of(
            new LevelMetal.Door(30, 10, 0, LockMetal.GOLD),
            new LevelMetal.Door(3, 10, 0, LockMetal.IRON));
    assertEquals(LockMetal.IRON, LevelMetal.of(0, 10, 0, doors).orElseThrow());
  }

  @Test
  void noDoorsMeansNoAnswer() {
    assertTrue(LevelMetal.of(0, 0, 0, List.of()).isEmpty());
  }
}
