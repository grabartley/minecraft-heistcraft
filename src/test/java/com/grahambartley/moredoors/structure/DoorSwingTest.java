package com.grahambartley.moredoors.structure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DoorSwingTest {

  private static SwingLeaf leaf(final int ticks) {
    return new SwingLeaf(Vec3d.ZERO, Direction.Axis.Y, 0.0f, 90.0f, ticks, List.of());
  }

  @Test
  @DisplayName("a swing lasts as long as its slowest leaf")
  void lastsAsLongAsItsSlowestLeaf() {
    assertEquals(12, new DoorSwing(BlockPos.ORIGIN, 0L, List.of(leaf(7), leaf(12))).ticks());
  }

  @Test
  @DisplayName("a swing with no leaves is empty and takes no time")
  void aSwingWithNoLeavesIsEmpty() {
    final DoorSwing swing = new DoorSwing(BlockPos.ORIGIN, 0L, List.of());

    assertTrue(swing.isEmpty());
    assertEquals(0, swing.ticks());
    assertFalse(new DoorSwing(BlockPos.ORIGIN, 0L, List.of(leaf(7))).isEmpty());
  }
}
