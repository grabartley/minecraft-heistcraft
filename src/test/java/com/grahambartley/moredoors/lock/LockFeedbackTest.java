package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.EnglishText;
import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class LockFeedbackTest {

  @BeforeAll
  static void registerLockSounds() {
    LockSounds.register();
  }

  @ParameterizedTest
  @CsvSource({
    "LOCKED,block.door.lock",
    "FITTED,block.door.lock",
    "UNLOCKED,block.door.unlock",
    "REFUSED,block.door.rattle",
    "NO_KEY,block.door.rattle",
    "NOT_LOCKABLE,block.door.rattle",
    "PICKED,block.door.unlock",
    "PICK_UNPICKABLE,block.door.rattle",
    "PICK_BROKEN,block.door.pick_break",
    "PICKING,block.door.pick",
    "PICK_GIVEN_UP,block.door.rattle"
  })
  @DisplayName("every outcome the door reacts to picks the sound that describes it")
  void everyAudibleOutcomeHasItsSound(final LockOutcome outcome, final String expected) {
    assertEquals(expected, LockFeedback.soundFor(outcome).orElseThrow().getId().getPath());
  }

  @Test
  @DisplayName("the picking progress the action bar shows has English text to show")
  void theProgressLineHasEnglishText() {
    assertTrue(
        EnglishText.hasTextFor(LockFeedback.PROGRESS_KEY),
        "No shipped text for " + LockFeedback.PROGRESS_KEY);
  }

  @ParameterizedTest
  @EnumSource(
      value = LockOutcome.class,
      names = {
        "LOCKED",
        "FITTED",
        "UNLOCKED",
        "REFUSED",
        "NO_KEY",
        "NOT_LOCKABLE",
        "PICKED",
        "PICKING",
        "PICK_UNPICKABLE",
        "PICK_BROKEN",
        "PICK_GIVEN_UP"
      },
      mode = EnumSource.Mode.EXCLUDE)
  @DisplayName("an outcome that changes nothing about the door makes no sound")
  void outcomesThatChangeNothingAreSilent(final LockOutcome outcome) {
    assertTrue(LockFeedback.soundFor(outcome).isEmpty());
  }
}
