package com.grahambartley.heistcraft.crew;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.EnumSet;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CrewOutcomeTest {

  @Test
  @DisplayName("only the changes that happened succeed")
  void succeeded() {
    assertEquals(
        EnumSet.of(
            CrewOutcome.CREATED,
            CrewOutcome.INVITED,
            CrewOutcome.JOINED,
            CrewOutcome.LEFT,
            CrewOutcome.DISBANDED,
            CrewOutcome.KICKED,
            CrewOutcome.COMMITTED),
        EnumSet.allOf(CrewOutcome.class).stream()
            .filter(CrewOutcome::succeeded)
            .collect(Collectors.toCollection(() -> EnumSet.noneOf(CrewOutcome.class))));
  }

  @Test
  @DisplayName("each outcome's key is its name in lower case")
  void key() {
    assertEquals(
        List.of("already_in_crew", "crew_full"),
        List.of(CrewOutcome.ALREADY_IN_CREW.key(), CrewOutcome.CREW_FULL.key()));
  }
}
