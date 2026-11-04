package com.grahambartley.moredoors.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.structure.DoorSwing;
import com.grahambartley.moredoors.structure.SwingCell;
import com.grahambartley.moredoors.structure.SwingLeaf;
import java.util.List;
import java.util.Set;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ClientDoorSwingsTest {

  private static final BlockPos KEY = new BlockPos(4, 64, 4);
  private static final BlockPos SHUT = KEY.east();
  private static final BlockPos SWUNG = KEY.north();
  private static final int TICKS = 10;

  private final ClientDoorSwings swings = new ClientDoorSwings();

  private static DoorSwing swing(
      final long start, final float from, final float to, final BlockPos live) {
    return new DoorSwing(
        KEY,
        start,
        List.of(
            new SwingLeaf(
                new Vec3d(0.5, 0.0, 0.5),
                Direction.Axis.Y,
                from,
                to,
                TICKS,
                List.of(new SwingCell(SHUT, live, null)))));
  }

  @Test
  @DisplayName("a swing hides the cell where it lives and asks for that cell to be redrawn")
  void aSwingHidesItsLiveCells() {
    final Set<BlockPos> redraw = swings.receive(swing(100L, 0.0f, 90.0f, SWUNG));

    assertEquals(Set.of(SWUNG), redraw);
    assertTrue(swings.hides(SWUNG));
    assertFalse(swings.hides(SHUT));
  }

  @Test
  @DisplayName("a finished swing shows the real cell again, then stops drawing a moment later")
  void aFinishedSwingHandsBackToTheWorld() {
    swings.receive(swing(100L, 0.0f, 90.0f, SWUNG));

    assertEquals(Set.of(), swings.tick(100.0 + TICKS - 1));
    assertEquals(Set.of(SWUNG), swings.tick(100.0 + TICKS));
    assertFalse(swings.hides(SWUNG));
    assertEquals(1, swings.drawable().size());

    swings.tick(100.0 + TICKS + ClientDoorSwings.HOLD_TICKS);
    assertTrue(swings.drawable().isEmpty());
  }

  @Test
  @DisplayName("a door turned back part way starts from where its leaf is, not from open")
  void aReversedSwingCarriesOnFromWhereItIs() {
    swings.receive(swing(100L, 0.0f, 90.0f, SWUNG));

    final Set<BlockPos> redraw = swings.receive(swing(105L, 90.0f, 0.0f, SHUT));

    final SwingLeaf leaf = swings.drawable().iterator().next().leaves().get(0);
    assertEquals(45.0f, leaf.fromDegrees(), 1.0e-4);
    assertEquals(0.0f, leaf.toDegrees());
    assertEquals(TICKS / 2, leaf.ticks());
    assertEquals(Set.of(SHUT, SWUNG), redraw);
    assertTrue(swings.hides(SHUT));
    assertFalse(swings.hides(SWUNG));
  }

  @Test
  @DisplayName("a cell in a swing reports where its leaf is turned to")
  void aLiveCellReportsItsPose() {
    swings.receive(swing(100L, 0.0f, 90.0f, SWUNG));

    final SwingPose pose = swings.poseAt(SWUNG, 105.0).orElseThrow();

    assertEquals(45.0f, pose.degrees(), 1.0e-4);
    assertEquals(SHUT, pose.drawnAt());
    assertEquals(new Vec3d(4.5, 64.0, 4.5), pose.pivot());
    assertTrue(swings.poseAt(SHUT, 105.0).isEmpty());
  }

  @Test
  @DisplayName("leaving a world forgets every swing")
  void clearForgetsEverything() {
    swings.receive(swing(100L, 0.0f, 90.0f, SWUNG));

    swings.clear();

    assertFalse(swings.hides(SWUNG));
    assertTrue(swings.drawable().isEmpty());
  }
}
