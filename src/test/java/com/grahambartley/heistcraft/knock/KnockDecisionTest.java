package com.grahambartley.heistcraft.knock;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class KnockDecisionTest {

  @ParameterizedTest(name = "{0}")
  @CsvSource({
    "an empty-handed survival hit on a door knocks,true,true,false,false,true,true",
    "a hit on anything but a door does not knock,false,true,false,false,true,false",
    "a hit holding an item is someone breaking or fighting,true,false,false,false,true,false",
    "a creative hit breaks the door at once so there is nothing to knock on,true,true,true,false,true,false",
    "a spectator cannot touch the door,true,true,false,true,true,false",
    "an operator can switch knocking off,true,true,false,false,false,false"
  })
  @DisplayName("only an empty-handed hit on a door by a player who can touch it knocks")
  void knocksOnlyWhenEveryConditionHolds(
      final String situation,
      final boolean door,
      final boolean emptyHanded,
      final boolean creative,
      final boolean spectator,
      final boolean enabled,
      final boolean knocks) {
    assertEquals(knocks, KnockDecision.knocks(door, emptyHanded, creative, spectator, enabled));
  }
}
