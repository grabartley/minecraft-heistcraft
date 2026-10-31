package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.EnglishText;
import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.sound.ModSounds;
import com.grahambartley.moredoors.sound.SoundCue;
import net.minecraft.sound.SoundCategory;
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
  static void registerSounds() {
    ModSounds.register();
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
    "PICK_GIVEN_UP,block.door.rattle",
    "ALREADY_FITTED,block.door.rattle",
    "DISABLED,block.door.rattle"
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
        "PICK_GIVEN_UP",
        "ALREADY_FITTED",
        "DISABLED"
      },
      mode = EnumSource.Mode.EXCLUDE)
  @DisplayName("an outcome that changes nothing about the door makes no sound")
  void outcomesThatChangeNothingAreSilent(final LockOutcome outcome) {
    assertTrue(LockFeedback.soundFor(outcome).isEmpty());
  }

  @ParameterizedTest
  @CsvSource({"SET,block.door.pick", "OVERSET,block.door.rattle", "DROPPED,block.door.rattle"})
  @DisplayName("every pin that moves in the lock makes the sound that describes it")
  void everyPinEventHasItsSound(final PickEvent event, final String expected) {
    assertEquals(expected, LockFeedback.pinSound(event).orElseThrow().sound().getId().getPath());
  }

  @Test
  @DisplayName("pin sounds play in the blocks mixer across a vanilla block sound's reach")
  void pinSoundsAreBlockSounds() {
    final SoundCue set = LockFeedback.pinSound(PickEvent.SET).orElseThrow();

    assertEquals(SoundCategory.BLOCKS, set.category());
    assertEquals(SoundCue.DEFAULT_RADIUS, set.radius());
  }

  @Test
  @DisplayName("overset and dropped pins sound different, so the player can tell them apart")
  void oversetAndDroppedAreDistinct() {
    assertTrue(
        LockFeedback.pinSound(PickEvent.OVERSET).orElseThrow().pitch()
            != LockFeedback.pinSound(PickEvent.DROPPED).orElseThrow().pitch());
  }

  @Test
  @DisplayName("a control that moved nothing makes no sound")
  void nothingMovedIsSilent() {
    assertTrue(LockFeedback.pinSound(PickEvent.NONE).isEmpty());
  }
}
