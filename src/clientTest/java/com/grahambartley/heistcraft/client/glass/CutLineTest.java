package com.grahambartley.heistcraft.client.glass;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShapes;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class CutLineTest {

  private static final double CLOSE = 1.0e-9;

  private static CutLine onFullBlock(final Direction side, final double depth) {
    return CutLine.on(VoxelShapes.fullCube(), side, depth).orElseThrow();
  }

  private static double lengthOf(final List<CutLine.Piece> pieces) {
    return pieces.stream().mapToDouble(CutLine.Piece::length).sum();
  }

  @ParameterizedTest(name = "{0} of the way is step {1}")
  @CsvSource({"0.0, 1", "0.124, 1", "0.125, 2", "0.5, 5", "0.99, 8", "1.0, 8"})
  @DisplayName("the line grows in 8 even steps")
  void growsInEightSteps(final double progress, final int step) {
    assertEquals(step, CutLine.stepsAt(progress));
  }

  @Test
  @DisplayName("each step adds an eighth of the way round, and the last closes the line")
  void eachStepAddsAnEighth() {
    final CutLine line = onFullBlock(Direction.NORTH, 0.0);
    final double around = 4 * 0.75;
    for (int step = 1; step <= CutLine.STEPS; step++) {
      assertEquals(around * step / CutLine.STEPS, lengthOf(line.pieces(step)), CLOSE);
    }
    final List<CutLine.Piece> whole = line.pieces(CutLine.STEPS);
    assertEquals(whole.getFirst().fromU(), whole.getLast().toU(), CLOSE);
    assertEquals(whole.getFirst().fromV(), whole.getLast().toV(), CLOSE);
  }

  @ParameterizedTest(name = "{0}")
  @EnumSource(Direction.class)
  @DisplayName("the line runs clockwise for whoever faces the glass")
  void runsClockwise(final Direction side) {
    final CutLine line = onFullBlock(side, 0.5 + side.getDirection().offset() * 0.5);
    final List<CutLine.Piece> pieces = line.pieces(CutLine.STEPS);
    for (int corner = 0; corner + 1 < pieces.size(); corner++) {
      final Vec3d turn =
          along(line, pieces.get(corner)).crossProduct(along(line, pieces.get(corner + 1)));
      assertTrue(turn.dotProduct(Vec3d.of(side.getVector())) < 0.0);
    }
  }

  private static Vec3d along(final CutLine line, final CutLine.Piece piece) {
    return line.at(piece.toU(), piece.toV(), 0.0)
        .subtract(line.at(piece.fromU(), piece.fromV(), 0.0));
  }

  @Test
  @DisplayName("the line sits just off the face that is being cut")
  void sitsOffTheFace() {
    assertEquals(new Vec3d(0.2, 0.3, -0.01), onFullBlock(Direction.NORTH, 0.0).at(0.2, 0.3, 0.01));
    assertEquals(new Vec3d(1.01, 0.3, 0.2), onFullBlock(Direction.EAST, 1.0).at(0.2, 0.3, 0.01));
    assertEquals(new Vec3d(0.2, 1.01, 0.3), onFullBlock(Direction.UP, 1.0).at(0.2, 0.3, 0.01));
  }

  @Test
  @DisplayName("the line on a pane spans every arm that shares the face")
  void spansTheWholePane() {
    final var post = VoxelShapes.cuboid(7 / 16.0, 0, 7 / 16.0, 9 / 16.0, 1, 9 / 16.0);
    final var arms = VoxelShapes.cuboid(0, 0, 7 / 16.0, 1, 1, 9 / 16.0);
    final CutLine line =
        CutLine.on(VoxelShapes.union(post, arms), Direction.NORTH, 7 / 16.0).orElseThrow();
    assertEquals(2 / 16.0, line.lowU(), CLOSE);
    assertEquals(14 / 16.0, line.highU(), CLOSE);
  }

  @Test
  @DisplayName("the line stays on a face too thin for the full margin")
  void staysOnAThinFace() {
    final var pane = VoxelShapes.cuboid(7 / 16.0, 0, 0, 9 / 16.0, 1, 1);
    final CutLine line = CutLine.on(pane, Direction.NORTH, 0.0).orElseThrow();
    assertEquals(7.5 / 16.0, line.lowU(), CLOSE);
    assertEquals(8.5 / 16.0, line.highU(), CLOSE);
  }

  @Test
  @DisplayName("there is no line where the block has no face")
  void noFaceNoLine() {
    assertTrue(CutLine.on(VoxelShapes.fullCube(), Direction.NORTH, 0.5).isEmpty());
    assertTrue(CutLine.on(VoxelShapes.empty(), Direction.NORTH, 0.0).isEmpty());
  }
}
