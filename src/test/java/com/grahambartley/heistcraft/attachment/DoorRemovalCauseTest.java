package com.grahambartley.heistcraft.attachment;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DoorRemovalCauseTest {

  @ParameterizedTest
  @CsvSource({
    "false, true, BROKEN",
    "false, false, REPLACED",
    "true, true, MOVED",
    "true, false, MOVED"
  })
  void causeFollowsWhatHappenedToTheDoor(
      final boolean moved, final boolean replacedByAir, final DoorRemovalCause expected) {
    assertEquals(expected, DoorRemovalCause.of(moved, replacedByAir));
  }
}
