package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.lock.LockOutcome;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BoxPickingTest {

  @ParameterizedTest
  @CsvSource({"NO_KEY,BOX_LOCKED", "PICKING,PICKING", "BUSY,BUSY"})
  @DisplayName(
      "a pick that cannot start on a box says the box is locked, never that a key is missing")
  void speaksAboutTheBox(final LockOutcome started, final LockOutcome said) {
    assertEquals(said, BoxPicking.onABox(started));
  }
}
