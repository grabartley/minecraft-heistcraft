package com.grahambartley.heistcraft.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LockpickingLayoutTest {

  private static final int X = LockpickingLayout.LOCK_X;
  private static final int Y = LockpickingLayout.LOCK_Y;

  @ParameterizedTest
  @CsvSource({"40,0,0", "40,40,45", "0,40,90", "-40,40,135", "-40,0,180"})
  @DisplayName("the mouse aims the pick around the top half of the lock")
  void aimsAroundTheLock(final int right, final int up, final int angle) {
    assertEquals(angle, LockpickingLayout.angleAt(X + right, Y - up));
  }

  @ParameterizedTest
  @CsvSource({"40,0", "-40,180"})
  @DisplayName("below the lock the pick rests against the nearer side")
  void belowTheLockClampsToTheSide(final int right, final int angle) {
    assertEquals(angle, LockpickingLayout.angleAt(X + right, Y + 30));
  }

  @Test
  @DisplayName("the lock and its face fit inside the well")
  void theLockFitsTheWell() {
    final SheetRegion face = LockFaceSheet.FACE.region();

    assertTrue(Y - face.height() / 2 >= LockpickingLayout.WELL_TOP);
    assertTrue(Y + face.height() / 2 <= LockpickingLayout.WELL_BOTTOM);
    assertTrue(X - face.width() / 2 >= LockpickingLayout.WELL_LEFT);
    assertTrue(X + face.width() / 2 <= LockpickingLayout.WELL_RIGHT);
  }

  @ParameterizedTest
  @CsvSource({"0", "45", "90", "180"})
  @DisplayName("the pick's rotation turns its handle to point where the player aimed")
  void theHandlePointsAtTheAim(final int angle) {
    final double rotation = Math.toRadians(LockpickingLayout.pickRotation(angle, 0.0f));
    final double spriteLean = Math.toRadians(LockpickingLayout.PICK_LEAN);
    final double handleX = Math.cos(spriteLean + rotation);
    final double handleY = Math.sin(spriteLean + rotation);

    assertEquals(Math.cos(Math.toRadians(angle)), handleX, 0.001);
    assertEquals(-Math.sin(Math.toRadians(angle)), handleY, 0.001);
  }

  @Test
  @DisplayName("a strained pick shudders from side to side, harder as strain rises")
  void strainShudders() {
    assertNotEquals(LockpickingLayout.shudder(0.5f, 0), LockpickingLayout.shudder(0.5f, 1));
    assertTrue(LockpickingLayout.shudder(1.0f, 0) > LockpickingLayout.shudder(0.2f, 0));
    assertEquals(0.0f, LockpickingLayout.shudder(0.0f, 0));
  }

  @ParameterizedTest
  @CsvSource({"-1.0,0", "0.0,0", "2.0,152", "1.0,152"})
  @DisplayName("the strain bar stays inside its track")
  void theStrainBarStaysInItsTrack(final float strain, final int width) {
    assertEquals(width, LockpickingLayout.strainWidth(strain));
  }
}
