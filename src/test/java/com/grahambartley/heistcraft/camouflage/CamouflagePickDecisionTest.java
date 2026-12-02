package com.grahambartley.heistcraft.camouflage;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CamouflagePickDecisionTest {

  private static final UUID ID = UUID.fromString("11111111-2222-3333-4444-555555555555");

  @ParameterizedTest(name = "fitted {0}, locked {1}, locks on {2}, key {3}")
  @CsvSource({
    "false, false, true, false, true",
    "true, false, true, false, true",
    "true, true, true, false, false",
    "true, true, true, true, true",
    "true, true, false, false, true"
  })
  @DisplayName("only a door that is really locked asks for its key before a repaint")
  void lockAllows(
      final boolean fitted,
      final boolean locked,
      final boolean locksEnabled,
      final boolean hasKey,
      final boolean expected) {
    final Optional<DoorLock> lock =
        fitted ? Optional.of(new DoorLock(ID, LockMetal.IRON, locked)) : Optional.empty();

    assertEquals(expected, CamouflagePickDecision.lockAllows(lock, locksEnabled, id -> hasKey));
  }

  @ParameterizedTest
  @CsvSource({
    "true, true, true, true, true, true",
    "false, true, true, true, true, false",
    "true, false, true, true, true, false",
    "true, true, false, true, true, false",
    "true, true, true, false, true, false",
    "true, true, true, true, false, false"
  })
  @DisplayName("a look is picked only by a sneaking player who may edit, with a copyable block")
  void picks(
      final boolean door,
      final boolean sneaking,
      final boolean mayEdit,
      final boolean enabled,
      final boolean copyable,
      final boolean expected) {
    assertEquals(
        expected, CamouflagePickDecision.picks(door, sneaking, mayEdit, enabled, copyable));
  }
}
