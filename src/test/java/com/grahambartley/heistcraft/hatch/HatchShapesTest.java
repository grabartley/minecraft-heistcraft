package com.grahambartley.heistcraft.hatch;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class HatchShapesTest {

  @Test
  @DisplayName("a shut leaf lies flush with the top of its cell")
  void shutIsFlush() {
    assertEquals(1.0, HatchShapes.shut().getBoundingBox().maxY);
  }

  @ParameterizedTest
  @EnumSource(
      value = Direction.class,
      names = {"NORTH", "SOUTH", "EAST", "WEST"})
  @DisplayName("a standing leaf and its rail hug the hinge side")
  void hugsTheHingeSide(final Direction columns) {
    final Box standing = HatchShapes.standing(columns).getBoundingBox();
    final Box rail = HatchShapes.rail(columns).getBoundingBox();
    final Direction hinge = columns.getOpposite();

    assertEquals(edgeOf(hinge), edge(standing, hinge));
    assertEquals(edgeOf(hinge), edge(rail, hinge));
  }

  private static double edgeOf(final Direction side) {
    return side.getDirection() == Direction.AxisDirection.POSITIVE ? 1.0 : 0.0;
  }

  private static double edge(final Box box, final Direction side) {
    return side.getDirection() == Direction.AxisDirection.POSITIVE
        ? box.getMax(side.getAxis())
        : box.getMin(side.getAxis());
  }
}
