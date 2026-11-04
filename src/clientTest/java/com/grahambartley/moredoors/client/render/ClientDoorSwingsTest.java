package com.grahambartley.moredoors.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.structure.DoorSwing;
import com.grahambartley.moredoors.structure.Hinge;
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

  private static final Object WORLD = new Object();
  private static final BlockPos KEY = new BlockPos(4, 64, 4);
  private static final BlockPos BOTTOM = KEY.east();
  private static final BlockPos TOP = BOTTOM.up();
  private static final int TICKS = 10;

  private final ClientDoorSwings swings = new ClientDoorSwings();

  private static SwingLeaf leaf(final float from, final float to, final SwingCell... cells) {
    return new SwingLeaf(
        new Hinge(new Vec3d(0.5, 0.0, 0.5), Direction.Axis.Y), from, to, TICKS, List.of(cells));
  }

  private static SwingCell opening(final BlockPos shut) {
    return new SwingCell(shut, shut.north(), null);
  }

  private static SwingCell closing(final BlockPos shut) {
    return new SwingCell(shut, shut, null);
  }

  private static DoorSwing swing(final SwingLeaf... leaves) {
    return new DoorSwing(KEY, List.of(leaves));
  }

  @Test
  @DisplayName("a swing hides the cells where they now stand and asks for them to be redrawn")
  void aSwingHidesItsLiveCells() {
    final Set<BlockPos> redraw = swings.receive(WORLD, swing(leaf(0, 90, opening(BOTTOM))), 100.0);

    assertEquals(Set.of(BOTTOM.north()), redraw);
    assertTrue(swings.hides(BOTTOM.north()));
    assertFalse(swings.hides(BOTTOM));
  }

  @Test
  @DisplayName("a swing starts when it arrives, so a slow connection does not cut it short")
  void aSwingStartsWhenItArrives() {
    swings.receive(WORLD, swing(leaf(0, 90, opening(BOTTOM))), 500.0);

    assertEquals(0.0f, swings.poseAt(BOTTOM.north(), 500.0).orElseThrow().degrees());
    assertEquals(45.0f, swings.poseAt(BOTTOM.north(), 505.0).orElseThrow().degrees(), 1.0e-4);
  }

  @Test
  @DisplayName("a finished swing shows the real cells again, then stops drawing a moment later")
  void aFinishedSwingHandsBackToTheWorld() {
    swings.receive(WORLD, swing(leaf(0, 90, opening(BOTTOM))), 100.0);

    assertEquals(Set.of(), swings.tick(WORLD, 100.0 + TICKS - 1));
    assertEquals(Set.of(BOTTOM.north()), swings.tick(WORLD, 100.0 + TICKS));
    assertFalse(swings.hides(BOTTOM.north()));
    assertEquals(1, swings.drawable().size());

    swings.tick(WORLD, 100.0 + TICKS + RunningLeaf.HOLD_TICKS);
    assertTrue(swings.drawable().isEmpty());
  }

  @Test
  @DisplayName("a door turned back part way carries on from where its leaf is, not from open")
  void aReversedSwingCarriesOnFromWhereItIs() {
    swings.receive(WORLD, swing(leaf(0, 90, opening(BOTTOM))), 100.0);

    final Set<BlockPos> redraw = swings.receive(WORLD, swing(leaf(90, 0, closing(BOTTOM))), 105.0);

    final SwingLeaf now = swings.drawable().get(0).leaf();
    assertEquals(1, swings.drawable().size());
    assertEquals(45.0f, now.fromDegrees(), 1.0e-4);
    assertEquals(TICKS / 2, now.ticks());
    assertEquals(Set.of(BOTTOM, BOTTOM.north()), redraw);
    assertTrue(swings.hides(BOTTOM));
    assertFalse(swings.hides(BOTTOM.north()));
  }

  @Test
  @DisplayName("the bottom half opening just after the top half leaves the top half turning")
  void dutchHalvesSwingOnTheirOwn() {
    swings.receive(WORLD, swing(leaf(0, 90, opening(TOP))), 100.0);
    swings.receive(WORLD, swing(leaf(0, 90, opening(BOTTOM))), 104.0);

    assertEquals(2, swings.drawable().size());
    assertEquals(0.0f, swings.poseAt(BOTTOM.north(), 104.0).orElseThrow().degrees());
    assertTrue(swings.poseAt(TOP.north(), 104.0).orElseThrow().degrees() > 0.0f);
    assertTrue(swings.hides(TOP.north()));
    assertTrue(swings.hides(BOTTOM.north()));
  }

  @Test
  @DisplayName("the same swing arriving twice in one tick still turns, once")
  void aRepeatedSwingInOneTickKeepsTurning() {
    swings.receive(WORLD, swing(leaf(0, 90, opening(BOTTOM))), 100.0);
    swings.receive(WORLD, swing(leaf(0, 90, opening(BOTTOM))), 100.0);

    assertEquals(1, swings.drawable().size());
    assertTrue(swings.hides(BOTTOM.north()));
  }

  @Test
  @DisplayName("a cell in a swing reports where its leaf is turned to and where it is drawn from")
  void aLiveCellReportsItsPose() {
    swings.receive(WORLD, swing(leaf(0, 90, opening(BOTTOM))), 100.0);

    final SwingPose pose = swings.poseAt(BOTTOM.north(), 105.0).orElseThrow();

    assertEquals(BOTTOM, pose.drawnAt());
    assertEquals(new Vec3d(4.5, 64.0, 4.5), pose.hinge().pivot());
    assertTrue(swings.poseAt(BOTTOM, 105.0).isEmpty());
  }

  @Test
  @DisplayName("moving to another world forgets every swing from the last one")
  void anotherWorldForgetsEverySwing() {
    swings.receive(WORLD, swing(leaf(0, 90, opening(BOTTOM))), 100.0);

    swings.tick(new Object(), 101.0);

    assertFalse(swings.hides(BOTTOM.north()));
    assertTrue(swings.drawable().isEmpty());
  }

  @Test
  @DisplayName("leaving a server forgets every swing")
  void clearForgetsEverything() {
    swings.receive(WORLD, swing(leaf(0, 90, opening(BOTTOM))), 100.0);

    swings.clear();

    assertFalse(swings.hides(BOTTOM.north()));
    assertTrue(swings.drawable().isEmpty());
  }
}
