package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.util.math.BlockBox;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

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
  @ValueSource(ints = {0, 7, 8, 15})
  @DisplayName("a chunk that gets placed can write the far end of an approach from any box edge")
  void approachIsWithinReach(final int edge) {
    final int lastReferencedChunk =
        VaultReach.reachingApproaches(new BlockBox(0, 0, 0, edge, 0, edge)).getMaxX() >> 4;
    final int lastWritable = ((lastReferencedChunk + 1) << 4) + 15;
    assertTrue(lastWritable >= edge + VaultApproach.LENGTH);
  }
}
