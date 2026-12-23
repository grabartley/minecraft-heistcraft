package com.grahambartley.heistcraft.crew;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CrewStateTest {

  @ParameterizedTest(name = "online {0}, alive {1}, same structure {2}, downed {3} is {4}")
  @CsvSource({
    "true,true,true,false,FINE",
    "true,true,true,true,DOWNED",
    "true,true,false,false,OUT",
    "true,true,false,true,OUT",
    "true,false,true,false,OUT",
    "false,false,false,false,OUT"
  })
  @DisplayName("a crewmate is fine or downed only when alive and inside the viewer's structure")
  void state(
      final boolean online,
      final boolean alive,
      final boolean shares,
      final boolean downed,
      final CrewState state) {
    assertEquals(state, CrewState.of(online, alive, shares, downed));
  }

  @ParameterizedTest
  @CsvSource({"FINE,fine", "DOWNED,downed", "OUT,out"})
  @DisplayName("each state has a lower case key for its text")
  void key(final CrewState state, final String key) {
    assertEquals(key, state.key());
  }
}
