package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PursuitOrderTest {

  @ParameterizedTest
  @CsvSource({
    "true,true,false,PURSUE",
    "true,false,true,PURSUE",
    "false,true,false,SEARCH",
    "false,true,true,SEARCH",
    "false,false,false,RETURN",
    "false,false,true,HOLD"
  })
  @DisplayName("a target comes first, then the last place one was seen, then the post")
  void decides(
      final boolean target, final boolean seen, final boolean atPost, final PursuitOrder order) {
    assertEquals(order, PursuitOrder.of(target, seen, atPost));
  }
}
