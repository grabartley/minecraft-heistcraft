package com.grahambartley.heistcraft.vault.site;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ShiftTurnsTest {

  @ParameterizedTest(name = "took part at {0}, asked about {1}")
  @CsvSource({"600, 600, true", "600, 13600, false", "0, 0, true", "-1, -1, true"})
  @DisplayName("a structure takes part in each shift change once")
  void tookPartIn(final long tookPartAt, final long asked, final boolean expected) {
    assertEquals(expected, ShiftTurns.NONE.after(tookPartAt).tookPartIn(asked));
  }

  @ParameterizedTest
  @CsvSource({"-1", "0", "600"})
  @DisplayName("a structure that has had no shift change took part in none")
  void noneTookPart(final long asked) {
    assertEquals(false, ShiftTurns.NONE.tookPartIn(asked));
  }

  @ParameterizedTest
  @CsvSource({"1", "2", "5"})
  @DisplayName("every shift change is counted")
  void countsChanges(final int changes) {
    ShiftTurns turns = ShiftTurns.NONE;
    for (int change = 0; change < changes; change++) {
      turns = turns.after(change * 1000L);
    }
    assertEquals(changes, turns.taken());
  }
}
