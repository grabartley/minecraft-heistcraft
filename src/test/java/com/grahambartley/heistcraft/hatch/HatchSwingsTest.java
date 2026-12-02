package com.grahambartley.heistcraft.hatch;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.structure.DoorMotion;
import com.grahambartley.heistcraft.structure.DoorStructure;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HatchSwingsTest {

  @ParameterizedTest
  @CsvSource({"EAST, 0", "SOUTH, 270", "WEST, 180", "NORTH, 90"})
  @DisplayName("a model drawn facing east turns to any side")
  void turnsAnEastFacingModel(final Direction columns, final float degrees) {
    assertEquals(degrees, HatchSwings.yawDegrees(columns));
  }

  @Test
  @DisplayName("the pivot runs along the top of the hinge edge")
  void pivotsOnTheTopOfTheHingeEdge() {
    final DoorStructure hatch =
        new DoorStructure(BlockPos.ORIGIN, Direction.EAST, 4, 3, 2, DoorMotion.HATCH);

    assertEquals(new Vec3d(0.0, 1.0, 0.5), HatchSwings.pivot(hatch, 0));
    assertEquals(new Vec3d(4.0, 1.0, 0.5), HatchSwings.pivot(hatch, 1));
  }
}
