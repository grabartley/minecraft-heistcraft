package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PursuitOrderTest {

  @ParameterizedTest
  @CsvSource({"true,false,PURSUE", "true,true,PURSUE", "false,false,RETURN", "false,true,HOLD"})
  @DisplayName("a target comes first, then the post")
  void decides(final boolean target, final boolean atPost, final PursuitOrder order) {
    assertEquals(order, PursuitOrder.of(target, atPost));
  }
}
