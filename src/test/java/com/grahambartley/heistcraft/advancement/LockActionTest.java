package com.grahambartley.heistcraft.advancement;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.lock.LockOutcome;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class LockActionTest {

  private static Stream<Arguments> outcomes() {
    return Stream.of(
        Arguments.of(LockOutcome.FITTED, Optional.of(LockAction.FITTED)),
        Arguments.of(LockOutcome.LOCKED, Optional.of(LockAction.LOCKED)),
        Arguments.of(LockOutcome.UNLOCKED, Optional.of(LockAction.UNLOCKED)),
        Arguments.of(LockOutcome.PICKED, Optional.empty()),
        Arguments.of(LockOutcome.REFUSED, Optional.empty()),
        Arguments.of(LockOutcome.PASS, Optional.empty()));
  }

  @ParameterizedTest
  @MethodSource("outcomes")
  @DisplayName("only an outcome where a key or a hand worked the lock is an action")
  void mapsTheOutcomes(final LockOutcome outcome, final Optional<LockAction> expected) {
    assertEquals(expected, LockAction.of(outcome));
  }
}
