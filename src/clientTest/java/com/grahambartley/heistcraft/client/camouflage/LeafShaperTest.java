package com.grahambartley.heistcraft.client.camouflage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class LeafShaperTest {

  private static final int STRIDE = 8;
  private static final float THICK = 0.25f;
  private static final float EPSILON = 1.0e-5f;

  private static int[] quad(final float[][] vertices) {
    final int[] data = new int[vertices.length * STRIDE];
    for (int vertex = 0; vertex < vertices.length; vertex++) {
      final float[] v = vertices[vertex];
      data[vertex * STRIDE] = Float.floatToRawIntBits(v[0]);
      data[vertex * STRIDE + 1] = Float.floatToRawIntBits(v[1]);
      data[vertex * STRIDE + 2] = Float.floatToRawIntBits(v[2]);
      data[vertex * STRIDE + 4] = Float.floatToRawIntBits(v[3]);
      data[vertex * STRIDE + 5] = Float.floatToRawIntBits(v[4]);
    }
    return data;
  }

  private static int[] faceOfCube(final Direction side) {
    final float dx = side.getOffsetX();
    final float dy = side.getOffsetY();
    final float dz = side.getOffsetZ();
    final float[][] corners = new float[4][5];
    final float[][] square = {{0f, 0f}, {0f, 1f}, {1f, 1f}, {1f, 0f}};
    for (int vertex = 0; vertex < 4; vertex++) {
      final float a = square[vertex][0];
      final float b = square[vertex][1];
      corners[vertex] =
          switch (side.getAxis()) {
            case X -> new float[] {dx > 0 ? 1f : 0f, b, a, a, b};
            case Y -> new float[] {a, dy > 0 ? 1f : 0f, b, a, b};
            case Z -> new float[] {a, b, dz > 0 ? 1f : 0f, a, b};
          };
    }
    return quad(corners);
  }

  private static float coordinate(final int[] data, final Direction.Axis axis, final int vertex) {
    final int element = axis == Direction.Axis.X ? 0 : axis == Direction.Axis.Y ? 1 : 2;
    return Float.intBitsToFloat(data[vertex * STRIDE + element]);
  }

  private static float span(final int[] data, final Direction.Axis axis) {
    float least = Float.POSITIVE_INFINITY;
    float most = Float.NEGATIVE_INFINITY;
    for (int vertex = 0; vertex < 4; vertex++) {
      least = Math.min(least, coordinate(data, axis, vertex));
      most = Math.max(most, coordinate(data, axis, vertex));
    }
    return most - least;
  }

  private static float uvSpan(final int[] data, final int element) {
    float least = Float.POSITIVE_INFINITY;
    float most = Float.NEGATIVE_INFINITY;
    for (int vertex = 0; vertex < 4; vertex++) {
      final float at = Float.intBitsToFloat(data[vertex * STRIDE + element]);
      least = Math.min(least, at);
      most = Math.max(most, at);
    }
    return most - least;
  }

  private static Direction hingeSide(final Direction facing, final DoorHinge hinge) {
    return hinge == DoorHinge.RIGHT ? facing.rotateYClockwise() : facing.rotateYCounterclockwise();
  }

  private static float edgeOf(final Direction side) {
    return side.getDirection() == Direction.AxisDirection.POSITIVE ? 1.0f : 0.0f;
  }

  private static Stream<Arguments> poses() {
    final List<Arguments> poses = new ArrayList<>();
    for (final Direction facing :
        List.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST)) {
      for (final DoorHinge hinge : DoorHinge.values()) {
        poses.add(Arguments.of(facing, hinge));
      }
    }
    return poses.stream();
  }

  @ParameterizedTest
  @MethodSource("poses")
  @DisplayName("the face seen from outside when shut ends up on the doorway side of the leaf")
  void theOuterFaceFacesTheDoorway(final Direction facing, final DoorHinge hinge) {
    final LeafShaper leaf = new LeafShaper(facing, hinge, THICK);
    final Direction side = hingeSide(facing, hinge);
    final Direction outer = facing.getOpposite();

    final LeafShaper.Shaped shaped = leaf.shape(faceOfCube(outer), outer).orElseThrow();

    final float expected = edgeOf(side) + (edgeOf(side) == 1.0f ? -THICK : THICK);
    for (int vertex = 0; vertex < 4; vertex++) {
      assertEquals(expected, coordinate(shaped.vertexData(), side.getAxis(), vertex), EPSILON);
    }
    assertNull(shaped.cullFace(), "a face set in from the cell edge must never be culled");
    assertEquals(side.getOpposite(), leaf.turned(outer));
  }

  @ParameterizedTest
  @MethodSource("poses")
  @DisplayName("the inner face lies flush on the hinge side and culls against the jamb")
  void theInnerFaceMeetsTheJamb(final Direction facing, final DoorHinge hinge) {
    final LeafShaper leaf = new LeafShaper(facing, hinge, THICK);
    final Direction side = hingeSide(facing, hinge);

    final LeafShaper.Shaped shaped = leaf.shape(faceOfCube(facing), facing).orElseThrow();

    for (int vertex = 0; vertex < 4; vertex++) {
      assertEquals(edgeOf(side), coordinate(shaped.vertexData(), side.getAxis(), vertex), EPSILON);
    }
    assertEquals(side, shaped.cullFace());
  }

  @ParameterizedTest
  @MethodSource("poses")
  @DisplayName("the top edge is a strip of the block's top, cut in step with its texture")
  void edgesAreStripsOfTheBlock(final Direction facing, final DoorHinge hinge) {
    final LeafShaper leaf = new LeafShaper(facing, hinge, THICK);
    final Direction side = hingeSide(facing, hinge);

    final LeafShaper.Shaped shaped =
        leaf.shape(faceOfCube(Direction.UP), Direction.UP).orElseThrow();

    assertEquals(THICK, span(shaped.vertexData(), side.getAxis()), EPSILON);
    assertEquals(Direction.UP, shaped.cullFace());
    assertEquals(
        1.0f,
        Math.min(uvSpan(shaped.vertexData(), 4), uvSpan(shaped.vertexData(), 5)) + 0.75f,
        EPSILON);
  }

  @ParameterizedTest
  @MethodSource("poses")
  @DisplayName("the free end keeps its cull face, so cells of a wide leaf meet with no inner wall")
  void theFreeEndCulls(final Direction facing, final DoorHinge hinge) {
    final LeafShaper leaf = new LeafShaper(facing, hinge, THICK);
    final Direction wasTheFreeEdge = hingeSide(facing, hinge).getOpposite();

    final LeafShaper.Shaped shaped =
        leaf.shape(faceOfCube(wasTheFreeEdge), wasTheFreeEdge).orElseThrow();

    assertEquals(facing, shaped.cullFace());
    assertEquals(THICK, span(shaped.vertexData(), hingeSide(facing, hinge).getAxis()), EPSILON);
  }

  @Test
  @DisplayName("a quad wholly outside the leaf is dropped")
  void aQuadOutsideTheLeafIsDropped() {
    final float[][] farSliver = {
      {0f, 1f, 0.9f, 0f, 0f},
      {0f, 1f, 1f, 0f, 1f},
      {1f, 1f, 1f, 1f, 1f},
      {1f, 1f, 0.9f, 1f, 0f}
    };
    final LeafShaper leaf = new LeafShaper(Direction.NORTH, DoorHinge.LEFT, THICK);

    assertTrue(leaf.shape(quad(farSliver), null).isEmpty());
  }
}
