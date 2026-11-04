package com.grahambartley.moredoors.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SwingLeafTest {

  private static SwingLeaf leaf(final float from, final float to, final int ticks) {
    return new SwingLeaf(Vec3d.ZERO, Direction.Axis.Y, from, to, ticks, List.of());
  }

  @ParameterizedTest
  @CsvSource({"-5, 0.0", "0, 0.0", "5, 0.5", "10, 1.0", "15, 1.0"})
  @DisplayName("progress runs from nought to one over the swing and holds at both ends")
  void progressIsClamped(final double ticksSinceStart, final double progress) {
    assertEquals(progress, leaf(0.0f, 90.0f, 10).progressAt(ticksSinceStart), 1.0e-9);
  }

  @ParameterizedTest
  @CsvSource({"0.0, 90.0", "0.5, 45.0", "1.0, 0.0"})
  @DisplayName("a closing leaf turns from its open angle back to nought")
  void degreesFollowProgress(final double eased, final float degrees) {
    assertEquals(degrees, leaf(90.0f, 0.0f, 10).degreesAt(eased), 1.0e-6);
  }

  @Test
  @DisplayName("a leaf picked up part way keeps its speed for the angle left to turn")
  void continuingFromPartWayShortensTheSwing() {
    final SwingLeaf resumed = leaf(0.0f, 90.0f, 10).from(45.0f);

    assertEquals(45.0f, resumed.fromDegrees());
    assertEquals(90.0f, resumed.toDegrees());
    assertEquals(5, resumed.ticks());
  }

  @Test
  @DisplayName("a leaf picked up at its end still takes one tick")
  void continuingFromTheEndTakesOneTick() {
    assertEquals(1, leaf(0.0f, 90.0f, 10).from(90.0f).ticks());
  }

  @Test
  @DisplayName("leaves match only when they turn about the same hinge")
  void leavesMatchOnTheirHinge() {
    final SwingLeaf leaf = leaf(0.0f, 90.0f, 10);

    assertTrue(leaf.turnsAbout(leaf(90.0f, 0.0f, 4)));
    assertFalse(
        leaf.turnsAbout(
            new SwingLeaf(new Vec3d(1.0, 0.0, 0.0), Direction.Axis.Y, 0, 90, 10, List.of())));
    assertFalse(leaf.turnsAbout(new SwingLeaf(Vec3d.ZERO, Direction.Axis.X, 0, 90, 10, List.of())));
  }

  @Test
  @DisplayName("a swing shorter than one tick is refused")
  void aSwingUnderOneTickIsRefused() {
    assertThrows(IllegalArgumentException.class, () -> leaf(0.0f, 90.0f, 0));
  }
}
