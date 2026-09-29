package com.grahambartley.moredoors.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.EnglishText;
import com.grahambartley.moredoors.lock.PinFeel;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

class PickReadoutTest {

  @ParameterizedTest
  @EnumSource(PinFeel.class)
  @DisplayName("every feel the lock reports has English text to show")
  void everyFeelHasEnglishText(final PinFeel feel) {
    assertTrue(EnglishText.hasTextFor(PickReadout.feelKey(feel)), "No text for " + feel);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        PickReadout.TENSION_KEY,
        PickReadout.PINS_KEY,
        PickReadout.HINT_KEY,
        PickReadout.SEIZED_HINT_KEY,
        PickReadout.OVERSET_HINT_KEY
      })
  @DisplayName("every line of the readout has English text to show")
  void everyReadoutLineHasEnglishText(final String key) {
    assertTrue(EnglishText.hasTextFor(key), "No text for " + key);
  }

  @ParameterizedTest
  @CsvSource({"BINDING,BINDING", "SET,SET", "OVERSET,FAILED", "SEIZED,FAILED"})
  @DisplayName("a feel worth flagging shows the icon that describes it")
  void flagsTheFeelsThatMatter(final PinFeel feel, final LockpickingSheet icon) {
    assertEquals(Optional.of(icon), PickReadout.feelIcon(feel));
  }

  @ParameterizedTest
  @EnumSource(value = PinFeel.class, names = "SPRINGY")
  @DisplayName("a springy pin shows no icon, since most pins feel that way")
  void aSpringyPinShowsNothing(final PinFeel feel) {
    assertEquals(Optional.empty(), PickReadout.feelIcon(feel));
  }

  @ParameterizedTest
  @CsvSource({
    "SPRINGY,more-doors.screen.lockpicking.hint",
    "BINDING,more-doors.screen.lockpicking.hint",
    "SET,more-doors.screen.lockpicking.hint",
    "SEIZED,more-doors.screen.lockpicking.hint.seized",
    "OVERSET,more-doors.screen.lockpicking.hint.overset"
  })
  @DisplayName("a pin that needs the player to back off says how, and any other shows the controls")
  void theHintTeachesTheWayOut(final PinFeel feel, final String expected) {
    assertEquals(expected, PickReadout.hintKey(feel));
  }
}
