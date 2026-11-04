package com.grahambartley.moredoors.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.structure.Hinge;
import com.grahambartley.moredoors.structure.SwingLeaf;
import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RunningLeafTest {

  private static SwingLeaf leaf(final float from, final float to) {
    return new SwingLeaf(Hinge.at(Direction.Axis.Y), from, to, 10, List.of());
  }

  private final RunningLeaf opening = new RunningLeaf(BlockPos.ORIGIN, leaf(0, 90), 100.0);

  @ParameterizedTest
  @CsvSource({"100, 0.0", "102.5, 14.0625", "105, 45.0", "110, 90.0", "130, 90.0"})
  @DisplayName("the leaf eases out of rest and into its stop")
  void degreesEaseInAndOut(final double now, final float degrees) {
    assertEquals(degrees, opening.degreesAt(now), 1.0e-4);
  }

  @Test
  @DisplayName("it turns for its ticks, then is drawn still for a short hold")
  void turnsThenHolds() {
    assertTrue(opening.isTurningAt(109.9));
    assertFalse(opening.isTurningAt(110.0));
    assertTrue(opening.isDrawnAt(110.0 + RunningLeaf.HOLD_TICKS - 0.1));
    assertFalse(opening.isDrawnAt(110.0 + RunningLeaf.HOLD_TICKS));
  }

  @Test
  @DisplayName("a leaf carried on by a reversal starts now, from where it had turned to")
  void carriedOnStartsFromTheCurrentAngle() {
    final RunningLeaf back = opening.carriedOnBy(leaf(90, 0), 105.0);

    assertEquals(105.0, back.startTick());
    assertEquals(45.0f, back.leaf().fromDegrees(), 1.0e-4);
    assertEquals(0.0f, back.leaf().toDegrees());
    assertEquals(5, back.leaf().ticks());
  }
}
