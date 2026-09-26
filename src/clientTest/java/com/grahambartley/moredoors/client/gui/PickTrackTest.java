package com.grahambartley.moredoors.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.moredoors.lock.PuzzleDifficulty;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PickTrackTest {

  private static final int PANEL_LEFT = 100;
  private static final PickTrack TRACK = new PickTrack(20, 101);

  @ParameterizedTest
  @CsvSource({"120, 0", "170, 50", "220, 100", "145, 25"})
  @DisplayName("the pick's position follows where the mouse sits along the track")
  void mapsTheMouseOntoTheTrack(final double mouseX, final int expected) {
    assertEquals(expected, TRACK.positionAt(mouseX, PANEL_LEFT));
  }

  @ParameterizedTest
  @CsvSource({"0, 0", "-500, 0", "1000, 100"})
  @DisplayName("a mouse off either end of the track stays on the track")
  void clampsAMouseOffTheTrack(final double mouseX, final int expected) {
    assertEquals(expected, TRACK.positionAt(mouseX, PANEL_LEFT));
  }

  @ParameterizedTest
  @CsvSource({"0, 120", "50, 170", "100, 220", "-10, 120", "500, 220"})
  @DisplayName("a position draws back at the pixel it came from")
  void mapsThePositionBackToAPixel(final int position, final int expected) {
    assertEquals(expected, TRACK.pixelFor(position, PANEL_LEFT));
  }

  @Test
  @DisplayName("every position on the track maps back to itself")
  void roundTripsEveryPosition() {
    for (int position = 0; position <= PuzzleDifficulty.TRACK_LENGTH; position++) {
      assertEquals(position, TRACK.positionAt(TRACK.pixelFor(position, PANEL_LEFT), PANEL_LEFT));
    }
  }

  @ParameterizedTest
  @CsvSource({"120, true", "170, true", "220, true", "119, false", "221, false", "0, false"})
  @DisplayName("only a click on the keyway itself counts as working the lock")
  void holdsOnlyTheKeyway(final double mouseX, final boolean held) {
    assertEquals(held, TRACK.holds(mouseX, PANEL_LEFT));
  }

  @Test
  @DisplayName("a track with no travel in it is refused")
  void refusesATrackWithNoTravel() {
    assertThrows(IllegalArgumentException.class, () -> new PickTrack(20, 1));
  }

  @ParameterizedTest
  @CsvSource({"50, 1, 51", "50, -1, 49", "50, 5, 55", "0, -5, 0", "100, 5, 100", "98, 5, 100"})
  @DisplayName("steering nudges the pick along the track and stops at either end")
  void steersAlongTheTrack(final int from, final int by, final int expected) {
    assertEquals(expected, TRACK.steered(from, by));
  }
}
