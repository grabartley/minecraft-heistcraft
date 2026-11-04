package com.grahambartley.moredoors.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.frame.Opening;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructurePlacer;
import com.grahambartley.moredoors.structure.Hinge;
import com.grahambartley.moredoors.structure.LeafOpening;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DrawbridgeChainRendererTest {

  private static final double TOLERANCE = 1.0e-3;
  private final DoorStructure door =
      DoorStructurePlacer.structureFor(new Opening(BlockPos.ORIGIN, Direction.NORTH, 3, 3), false);
  private final LeafSwing leaf =
      new LeafSwing(
          new LeafOpening(new Hinge(new Vec3d(0.5, 0.0, 0.9), Direction.Axis.X), 90.0f), 3);

  @Test
  @DisplayName("a chain's anchor stays in the doorway head however far the deck has lowered")
  void theAnchorStaysPut() {
    assertEquals(
        DrawbridgeChainRenderer.spanFor(door, leaf, 0.0, false).anchor(),
        DrawbridgeChainRenderer.spanFor(door, leaf, 1.0, false).anchor());
  }

  @Test
  @DisplayName("a chain pays out as the deck lowers")
  void theChainPaysOut() {
    assertTrue(
        DrawbridgeChainRenderer.spanFor(door, leaf, 1.0, false).length()
            > DrawbridgeChainRenderer.spanFor(door, leaf, 0.5, false).length());
  }

  @Test
  @DisplayName("the two chains sit at the two sides of the door")
  void theChainsSitAtTheSides() {
    assertEquals(
        door.width() - 2.0 * DrawbridgeChainRenderer.SIDE_INSET,
        DrawbridgeChainRenderer.spanFor(door, leaf, 0.0, true)
            .anchor()
            .distanceTo(DrawbridgeChainRenderer.spanFor(door, leaf, 0.0, false).anchor()),
        TOLERANCE);
  }
}
