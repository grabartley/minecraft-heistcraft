package com.grahambartley.heistcraft.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.structure.DoorMotion;
import com.grahambartley.heistcraft.structure.DoorStructure;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HatchHandlesTest {

  @Test
  @DisplayName("every plain hatch has a handle model, and the vault hatch has its wheel")
  void plainHatchesHaveHandles() {
    assertEquals(3, HatchHandles.all().size());
  }

  @Test
  @DisplayName("a handle sits on the free edge at the middle of the leaf")
  void sitsOnTheFreeEdge() {
    final DoorStructure hatch =
        new DoorStructure(BlockPos.ORIGIN, Direction.EAST, 4, 3, 2, DoorMotion.HATCH);

    assertEquals(new Vec3d(1.0, 0.0, 1.0), HatchHandles.cellOfHandle(hatch, 0));
    assertEquals(new Vec3d(2.0, 0.0, 1.0), HatchHandles.cellOfHandle(hatch, 1));
  }
}
