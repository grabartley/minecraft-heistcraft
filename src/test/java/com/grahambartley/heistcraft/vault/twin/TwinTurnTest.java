package com.grahambartley.heistcraft.vault.twin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TwinTurnTest {

  private static final UUID ADA = new UUID(0, 1);
  private static final UUID BEN = new UUID(0, 2);

  @ParameterizedTest
  @CsvSource({"100,true", "120,true", "80,true", "121,false", "79,false"})
  @DisplayName("two players open the lock when their turns are at most 20 ticks apart")
  void twoHandsInTime(final long tick, final boolean opens) {
    assertEquals(opens, new TwinTurn(ADA, 100).opensWith(new TwinTurn(BEN, tick)));
  }

  @Test
  @DisplayName("one player cannot turn both keyholes")
  void oneHandNeverOpens() {
    assertEquals(false, new TwinTurn(ADA, 100).opensWith(new TwinTurn(ADA, 100)));
  }

  @ParameterizedTest
  @CsvSource({"99,false", "100,true", "120,true", "121,false"})
  @DisplayName("a turned keyhole stays turned for 20 ticks")
  void staysTurned(final long now, final boolean recent) {
    assertEquals(recent, new TwinTurn(ADA, 100).isRecent(now));
  }

  @Test
  void needsAPlayer() {
    assertThrows(IllegalArgumentException.class, () -> new TwinTurn(null, 0));
  }
}
