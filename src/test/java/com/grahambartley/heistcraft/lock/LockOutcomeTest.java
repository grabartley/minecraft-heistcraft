package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class LockOutcomeTest {

  @ParameterizedTest
  @EnumSource(
      value = LockOutcome.class,
      names = {"PASS", "BUSY"},
      mode = EnumSource.Mode.EXCLUDE)
  @DisplayName("every outcome the player is told about has English text to tell them")
  void everySpokenOutcomeHasEnglishText(final LockOutcome outcome) {
    assertTrue(outcome.speaks(), outcome + " should speak to the player");
    assertTrue(
        EnglishText.hasTextFor(outcome.translationKey()),
        "No shipped text for " + outcome.translationKey());
  }

  @ParameterizedTest
  @EnumSource(
      value = LockOutcome.class,
      names = {"PASS", "BUSY"})
  @DisplayName("an outcome the player has already been told about says nothing again")
  void silentOutcomesSayNothing(final LockOutcome outcome) {
    assertFalse(outcome.speaks());
    assertThrows(IllegalStateException.class, outcome::translationKey);
  }

  @ParameterizedTest
  @CsvSource({
    "REFUSED,SEALED",
    "NO_KEY,SEALED",
    "PICK_UNPICKABLE,SEAL_UNPICKABLE",
    "PICKING,PICKING",
    "PASS,PASS"
  })
  @DisplayName("a sealed door swaps the lock lines that talk about a key or breaking the door")
  void aSealedDoorHasItsOwnWords(final LockOutcome outcome, final LockOutcome expected) {
    assertEquals(expected, outcome.onSealedDoor());
  }
}
