package com.grahambartley.heistcraft.vault.bag;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BagLoadTest {

  @ParameterizedTest
  @CsvSource({
    "0,4,64,25",
    "0,36,64,2",
    "72,36,1,0",
    "75,25,1,1",
    "76,25,1,0",
    "0,1,16,16",
    "100,1,1,0",
    "140,1,5,0"
  })
  @DisplayName("a bag takes whole items up to 100 weight")
  void takesUpToCapacity(final int held, final int each, final int count, final int taken) {
    assertEquals(taken, BagLoad.roomFor(held, each, count));
  }

  @ParameterizedTest
  @CsvSource({"9,false", "10,true", "36,true"})
  @DisplayName("loot is heavy from 10 weight")
  void heavyFromTen(final int weight, final boolean heavy) {
    assertEquals(heavy, BagLoad.isHeavy(weight));
  }

  @ParameterizedTest
  @CsvSource({"64,1", "99,1", "16,4", "1,8"})
  @DisplayName("an item with no listed weight weighs more the fewer fit in a stack, never heavy")
  void unlistedWeights(final int maxCount, final int weight) {
    assertEquals(weight, BagLoad.unlistedWeight(maxCount));
  }
}
