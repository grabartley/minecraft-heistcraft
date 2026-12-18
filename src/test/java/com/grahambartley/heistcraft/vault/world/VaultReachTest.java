package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.BlockBox;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultReachTest {

  @ParameterizedTest
  @CsvSource({"-128,143,true", "-129,143,false", "-128,144,false", "0,15,true", "-144,-129,false"})
  @DisplayName("a layout must stay within the eight chunks vanilla references round its start")
  void acrossX(final int minX, final int maxX, final boolean expected) {
    assertEquals(expected, VaultReach.isReferenced(new BlockBox(minX, 0, 0, maxX, 9, 9), 0, 0));
    assertEquals(expected, VaultReach.isReferenced(new BlockBox(0, 0, minX, 9, 9, maxX), 0, 0));
  }

  @ParameterizedTest
  @CsvSource({"3,-80,63,true", "3,-81,63,false", "-2,-160,-17,true", "-2,-161,-17,false"})
  @DisplayName("the eight chunks are counted from the start chunk, wherever it is")
  void fromTheStartChunk(final int chunkX, final int minX, final int maxX, final boolean expected) {
    assertEquals(
        expected, VaultReach.isReferenced(new BlockBox(minX, 0, 0, maxX, 9, 9), chunkX, 0));
  }

  @ParameterizedTest
  @CsvSource({"-112,127,true", "-113,127,false", "-112,128,false", "0,15,true"})
  @DisplayName(
      "a layout must stay one chunk inside that reach, so features beside it can find its start")
  void guardedAcrossX(final int minX, final int maxX, final boolean expected) {
    assertEquals(expected, VaultReach.isGuarded(new BlockBox(minX, 0, 0, maxX, 9, 9), 0, 0));
    assertEquals(expected, VaultReach.isGuarded(new BlockBox(0, 0, minX, 9, 9, maxX), 0, 0));
  }
}
