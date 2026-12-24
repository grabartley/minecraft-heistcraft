package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SquadSizeTest {

  @ParameterizedTest
  @CsvSource({
    "1,100,2",
    "2,100,3",
    "4,100,5",
    "1,200,4",
    "2,200,6",
    "1,25,1",
    "4,25,1",
    "4,400,20",
    "0,100,2",
    "30,100,9"
  })
  void scalesWithPlayersAndEnemyScale(final int players, final int scale, final int expected) {
    assertEquals(expected, SquadSize.of(players, scale, false));
  }

  @ParameterizedTest
  @CsvSource({"1,100,3", "4,100,6", "8,100,10", "1,25,2", "1,200,5"})
  @DisplayName("an alarm raised by a notorious player brings one more Turnkey")
  void aNotoriousRaiserBringsOneMore(final int players, final int scale, final int expected) {
    assertEquals(expected, SquadSize.of(players, scale, true));
  }
}
