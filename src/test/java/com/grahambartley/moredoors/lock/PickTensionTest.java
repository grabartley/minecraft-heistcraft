package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PickTensionTest {

  private static PickTension heldAt(final int position) {
    return PickTension.SLACK.movedTo(position, true);
  }

  @Test
  @DisplayName("a pin sets only after the pick is held steady on it")
  void setsOnlyAfterHoldingSteady() {
    PickTension tension = heldAt(40);
    for (int tick = 0; tick < PickTension.TICKS_TO_SET - 1; tick++) {
      tension = tension.worked(PinFeel.BINDING);
      assertFalse(tension.hasSet(), "the pin set after only " + (tick + 1) + " ticks");
    }

    assertTrue(tension.worked(PinFeel.BINDING).hasSet());
  }

  @Test
  @DisplayName("holding the wrong spot strains the pick rather than setting anything")
  void strainsWhenHeldOffThePin() {
    PickTension tension = heldAt(10);
    for (int tick = 0; tick < PickTension.TICKS_TO_STRAIN; tick++) {
      tension = tension.worked(PinFeel.COLD);
    }

    assertTrue(tension.hasStrained());
    assertFalse(tension.hasSet());
  }

  @Test
  @DisplayName("letting go of the tension gives up whatever progress it had")
  void slackeningLosesTheProgress() {
    PickTension tension = heldAt(40).worked(PinFeel.BINDING).worked(PinFeel.BINDING);

    assertEquals(0.0f, tension.movedTo(40, false).settleProgress());
    assertFalse(tension.movedTo(40, false).worked(PinFeel.BINDING).hasSet());
  }

  @Test
  @DisplayName("sliding the pick along the lock restarts the hold")
  void movingRestartsTheHold() {
    final PickTension settled = heldAt(40).worked(PinFeel.BINDING).worked(PinFeel.BINDING);

    assertEquals(0.0f, settled.movedTo(41, true).settleProgress());
    assertEquals(41, settled.movedTo(41, true).position());
  }

  @Test
  @DisplayName("the settle reads as a fraction the screen can draw")
  void reportsItsProgressAsAFraction() {
    PickTension tension = heldAt(40);
    for (int tick = 0; tick < PickTension.TICKS_TO_SET / 2; tick++) {
      tension = tension.worked(PinFeel.BINDING);
    }

    assertEquals(0.5f, tension.settleProgress(), 0.06f);
  }

  @Test
  @DisplayName("a position off the track is pulled back onto it")
  void keepsThePickOnTheTrack() {
    assertEquals(0, PickTension.SLACK.movedTo(-40, true).position());
    assertEquals(PuzzleDifficulty.TRACK_LENGTH, PickTension.SLACK.movedTo(4000, true).position());
  }

  @Test
  @DisplayName("easing the tension clears the strain without letting go")
  void easingClearsTheStrain() {
    final PickTension strained = heldAt(10).worked(PinFeel.COLD).worked(PinFeel.COLD);

    assertEquals(0, strained.eased().straining());
    assertTrue(strained.eased().held());
  }

  @Test
  @DisplayName("sweeping the pick with tension held keeps straining it, so a search is never free")
  void sweepingWithTensionStillStrains() {
    PickTension tension = heldAt(10);
    for (int tick = 0; tick < PickTension.TICKS_TO_STRAIN; tick++) {
      tension = tension.movedTo(10 + tick, true).worked(PinFeel.COLD);
    }

    assertTrue(tension.hasStrained());
  }

  @Test
  @DisplayName("letting go of the tension clears the strain, which is how a pick is saved")
  void lettingGoClearsTheStrain() {
    final PickTension strained = heldAt(10).worked(PinFeel.COLD).worked(PinFeel.COLD);

    assertEquals(0, strained.movedTo(10, false).straining());
    assertEquals(0, strained.movedTo(10, false).movedTo(12, true).straining());
  }
}
