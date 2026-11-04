package com.grahambartley.moredoors.structure;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DoorSwingTest {

  @Test
  @DisplayName("a swing with no leaves is empty")
  void aSwingWithNoLeavesIsEmpty() {
    assertTrue(new DoorSwing(BlockPos.ORIGIN, List.of()).isEmpty());
    assertFalse(
        new DoorSwing(
                BlockPos.ORIGIN,
                List.of(new SwingLeaf(Hinge.at(Direction.Axis.Y), 0, 90, 7, List.of())))
            .isEmpty());
  }
}
