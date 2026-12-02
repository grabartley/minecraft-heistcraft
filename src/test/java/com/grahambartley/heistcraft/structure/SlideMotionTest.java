package com.grahambartley.heistcraft.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SlideMotionTest {

  private static final long START = 1_000L;

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  @DisplayName("a resting door is already where it is heading")
  void aRestingDoorIsSettled(final boolean open) {
    final SlideMotion resting = SlideMotion.resting(open);

    assertEquals(open ? 1.0 : 0.0, resting.progressAt(0.0));
    assertTrue(resting.settledAt(0.0));
  }

  @Test
  @DisplayName("an opening door moves at a steady rate from where it started")
  void anOpeningDoorMovesSteadily() {
    final SlideMotion opening = new SlideMotion(0.0, true, START, 20.0);

    assertEquals(0.0, opening.progressAt(START));
    assertEquals(0.5, opening.progressAt(START + 10.0), 1.0e-9);
    assertEquals(1.0, opening.progressAt(START + 20.0));
    assertFalse(opening.settledAt(START + 19.0));
    assertTrue(opening.settledAt(START + 20.0));
  }

  @Test
  @DisplayName("progress read before the motion started is where it started")
  void progressBeforeTheStartIsTheStart() {
    assertEquals(0.3, new SlideMotion(0.3, true, START, 20.0).progressAt(START - 50.0), 1.0e-9);
  }

  @Test
  @DisplayName("a closing door moves back toward shut and stops there")
  void aClosingDoorStopsShut() {
    final SlideMotion closing = new SlideMotion(1.0, false, START, 20.0);

    assertEquals(0.75, closing.progressAt(START + 5.0), 1.0e-9);
    assertEquals(0.0, closing.progressAt(START + 400.0));
  }

  @Test
  @DisplayName("turning round mid-slide carries on from where the panel is, not from an end")
  void turningRoundKeepsThePanelWhereItIs() {
    final SlideMotion opening = new SlideMotion(0.0, true, START, 20.0);
    final SlideMotion closing = opening.toward(false, START + 8, 20.0);

    assertEquals(0.4, closing.from(), 1.0e-9);
    assertEquals(0.4, closing.progressAt(START + 8.0), 1.0e-9);
    assertEquals(0.2, closing.progressAt(START + 12.0), 1.0e-9);
  }

  @Test
  @DisplayName("repeated reversal never leaves the panel outside its travel")
  void repeatedReversalStaysInRange() {
    SlideMotion motion = SlideMotion.CLOSED;
    for (int tick = 0; tick < 200; tick++) {
      motion = motion.toward(tick % 3 != 0, START + tick, 7.0);
      final double progress = motion.progressAt(START + tick + 0.5);
      assertTrue(progress >= 0.0 && progress <= 1.0, "progress " + progress + " at " + tick);
    }
  }

  @Test
  @DisplayName("a slide that takes no time arrives at once")
  void aSlideThatTakesNoTimeArrivesAtOnce() {
    final SlideMotion snap = SlideMotion.CLOSED.toward(true, START, 0.0);

    assertEquals(1.0, snap.progressAt(START));
    assertTrue(snap.settledAt(START));
  }

  @Test
  @DisplayName("out of range starting points and negative durations are brought into range")
  void valuesAreBroughtIntoRange() {
    final SlideMotion wild = new SlideMotion(3.0, false, START, -4.0);

    assertEquals(1.0, wild.from());
    assertEquals(0.0, wild.fullTravelTicks());
  }

  @Test
  @DisplayName("a motion survives being written out and read back")
  void survivesARoundTrip() {
    final SlideMotion motion = new SlideMotion(0.25, true, 123_456L, 27.5);

    assertEquals(
        motion,
        SlideMotion.CODEC
            .parse(
                JsonOps.INSTANCE,
                SlideMotion.CODEC.encodeStart(JsonOps.INSTANCE, motion).getOrThrow())
            .getOrThrow());
  }
}
