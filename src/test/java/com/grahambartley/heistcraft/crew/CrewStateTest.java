package com.grahambartley.heistcraft.crew;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CrewStateTest {

  @ParameterizedTest(name = "online {0}, alive {1}, same structure {2} is {3}")
  @CsvSource({
    "true,true,true,FINE",
    "true,true,false,OUT",
    "true,false,true,OUT",
    "false,false,false,OUT"
  })
  @DisplayName("a crewmate is fine only when alive and inside the viewer's structure")
  void state(
      final boolean online, final boolean alive, final boolean shares, final CrewState state) {
    assertEquals(state, CrewState.of(online, alive, shares));
  }

  @ParameterizedTest
  @CsvSource({"FINE,fine", "OUT,out"})
  @DisplayName("each state has a lower case key for its text")
  void key(final CrewState state, final String key) {
    assertEquals(key, state.key());
  }
}
