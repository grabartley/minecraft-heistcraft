package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.hatch.HatchLayout;
import com.grahambartley.heistcraft.hatch.HatchOpening;
import com.grahambartley.heistcraft.structure.DoorStructure;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class HatchLockPoseTest {

  private static DoorStructure hatch(final Direction facing) {
    return HatchLayout.structureFor(new HatchOpening(BlockPos.ORIGIN, 5, 5), facing, false);
  }

  @Test
  @DisplayName("the top lock sits above the leaf and the bottom lock below it")
  void sitsOnBothFaces() {
    final DoorStructure hatch = hatch(Direction.NORTH);

    assertTrue(HatchLockPose.of(hatch, LockFace.FRONT).offset().getY() > 1.0);
    assertTrue(HatchLockPose.of(hatch, LockFace.BACK).offset().getY() < 13.0 / 16.0);
  }

  @ParameterizedTest
  @EnumSource(
      value = Direction.class,
      names = {"NORTH", "SOUTH", "EAST", "WEST"})
  @DisplayName("the lock sits near the free edge at the middle of it, whichever way it faces")
  void sitsNearTheFreeEdge(final Direction facing) {
    final DoorStructure hatch = hatch(facing);
    final double out =
        HatchLockPose.of(hatch, LockFace.FRONT)
            .offset()
            .subtract(0.5, 0.0, 0.5)
            .dotProduct(net.minecraft.util.math.Vec3d.of(hatch.widthDirection().getVector()));
    final double along =
        HatchLockPose.of(hatch, LockFace.FRONT)
            .offset()
            .subtract(0.5, 0.0, 0.5)
            .dotProduct(net.minecraft.util.math.Vec3d.of(hatch.rowDirection().getVector()));

    assertEquals(5 - 0.5 - HatchLockPose.FROM_FREE_EDGE, out, 1.0e-9);
    assertEquals(2.0, along, 1.0e-9);
  }
}
