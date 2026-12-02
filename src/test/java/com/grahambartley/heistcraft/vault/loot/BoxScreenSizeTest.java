package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BoxScreenSizeTest {

  @ParameterizedTest
  @CsvSource({"0,1", "1,1", "9,1", "10,2", "27,3", "28,4", "54,6", "55,6", "500,6"})
  void fitsTheRollWithinWhatAContainerScreenCanShow(final int stacks, final int rows) {
    assertEquals(rows, BoxScreenSize.rows(stacks));
  }
}
