package com.grahambartley.heistcraft.vault.heat;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CreepPathTest {

  @ParameterizedTest
  @CsvSource({"0,0,5,0,1,0", "0,0,0,-5,0,-1", "0,0,5,3,1,0", "0,0,3,5,0,1", "2,2,2,2,2,2"})
  @DisplayName("sculk walks one block along the longer axis toward the noise")
  void steps(
      final int x, final int z, final int toX, final int toZ, final int nextX, final int nextZ) {
    assertArrayEquals(new int[] {nextX, nextZ}, CreepPath.stepToward(x, z, toX, toZ));
  }
}
