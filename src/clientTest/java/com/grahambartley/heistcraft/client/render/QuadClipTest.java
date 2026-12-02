package com.grahambartley.heistcraft.client.render;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class QuadClipTest {

  private static final int STRIDE = 8;
  private static final float EPSILON = 1.0e-6f;

  private static int[] quad(final float[][] vertices) {
    final int[] data = new int[vertices.length * STRIDE];
    for (int vertex = 0; vertex < vertices.length; vertex++) {
      final float[] v = vertices[vertex];
      data[vertex * STRIDE] = Float.floatToRawIntBits(v[0]);
      data[vertex * STRIDE + 1] = Float.floatToRawIntBits(v[1]);
      data[vertex * STRIDE + 2] = Float.floatToRawIntBits(v[2]);
      data[vertex * STRIDE + 3] = 0xFFFFFFFF;
      data[vertex * STRIDE + 4] = Float.floatToRawIntBits(v[3]);
      data[vertex * STRIDE + 5] = Float.floatToRawIntBits(v[4]);
    }
    return data;
  }

  private static int[] southFace() {
    return quad(
        new float[][] {
          {0f, 1f, 0.6f, 0.0f, 0.0f},
          {0f, 0f, 0.6f, 0.0f, 1.0f},
          {1f, 0f, 0.6f, 1.0f, 1.0f},
          {1f, 1f, 0.6f, 1.0f, 0.0f}
        });
  }

  private static float at(final int[] data, final int vertex, final int element) {
    return Float.intBitsToFloat(data[vertex * STRIDE + element]);
  }

  @Test
  @DisplayName("a face wholly inside the range is kept exactly as it was")
  void aFaceInsideIsKept() {
    final int[] face = southFace();

    assertSame(face, QuadClip.clip(face, Direction.Axis.Y, 0f, 1f).orElseThrow());
  }

  @Test
  @DisplayName("a face wholly above the range is dropped")
  void aFaceAboveIsDropped() {
    assertTrue(QuadClip.clip(southFace(), Direction.Axis.Y, -1f, 0f).isEmpty());
  }

  @Test
  @DisplayName("a face cut at a quarter keeps its bottom three quarters and the matching texture")
  void aFaceCutFromAboveKeepsItsBottom() {
    final int[] clipped = QuadClip.clip(southFace(), Direction.Axis.Y, 0f, 0.75f).orElseThrow();

    assertEquals(0.75f, at(clipped, 0, QuadClip.Y), EPSILON);
    assertEquals(0.25f, at(clipped, 0, QuadClip.V), EPSILON);
    assertEquals(0.75f, at(clipped, 3, QuadClip.Y), EPSILON);
    assertEquals(0.25f, at(clipped, 3, QuadClip.V), EPSILON);
    assertEquals(0f, at(clipped, 1, QuadClip.Y), EPSILON);
    assertEquals(1f, at(clipped, 1, QuadClip.V), EPSILON);
  }

  @Test
  @DisplayName("a face cut to its top quarter keeps only the strip the housing is drawn from")
  void aFaceCutFromBelowKeepsItsTop() {
    final int[] clipped = QuadClip.clip(southFace(), Direction.Axis.Y, 0.75f, 1f).orElseThrow();

    assertEquals(1f, at(clipped, 0, QuadClip.Y), EPSILON);
    assertEquals(0f, at(clipped, 0, QuadClip.V), EPSILON);
    assertEquals(0.75f, at(clipped, 1, QuadClip.Y), EPSILON);
    assertEquals(0.25f, at(clipped, 1, QuadClip.V), EPSILON);
    assertEquals(0.75f, at(clipped, 2, QuadClip.Y), EPSILON);
    assertEquals(0.25f, at(clipped, 2, QuadClip.V), EPSILON);
  }

  @Test
  @DisplayName("cutting a face never moves it sideways or changes its colour")
  void aCutFaceStaysInPlace() {
    final int[] face = southFace();
    final int[] clipped = QuadClip.clip(face, Direction.Axis.Y, 0.25f, 0.5f).orElseThrow();

    for (int vertex = 0; vertex < QuadClip.VERTICES; vertex++) {
      assertEquals(at(face, vertex, QuadClip.X), at(clipped, vertex, QuadClip.X), EPSILON);
      assertEquals(at(face, vertex, QuadClip.Z), at(clipped, vertex, QuadClip.Z), EPSILON);
      assertEquals(face[vertex * STRIDE + 3], clipped[vertex * STRIDE + 3]);
      assertEquals(at(face, vertex, QuadClip.U), at(clipped, vertex, QuadClip.U), EPSILON);
    }
    assertEquals(0.5f, at(clipped, 0, QuadClip.V), EPSILON);
    assertEquals(0.75f, at(clipped, 1, QuadClip.V), EPSILON);
  }

  @Test
  @DisplayName("a flat face is kept on the edge of the range and dropped outside it")
  void aFlatFaceIsKeptOnlyInsideTheRange() {
    final int[] top =
        quad(
            new float[][] {
              {0f, 1f, 0.4f, 0f, 0f}, {0f, 1f, 0.6f, 0f, 1f},
              {1f, 1f, 0.6f, 1f, 1f}, {1f, 1f, 0.4f, 1f, 0f}
            });

    assertArrayEquals(top, QuadClip.clip(top, Direction.Axis.Y, 0f, 1f).orElseThrow());
    assertTrue(QuadClip.clip(top, Direction.Axis.Y, 0f, 0.75f).isEmpty());
  }

  @Test
  @DisplayName("a face moved to a height keeps its outline and texture, at that height")
  void aMovedFaceKeepsEverythingButItsHeight() {
    final int[] face = southFace();
    final int[] moved = QuadClip.movedTo(face, Direction.Axis.Y, 0.75f);

    for (int vertex = 0; vertex < QuadClip.VERTICES; vertex++) {
      assertEquals(0.75f, at(moved, vertex, QuadClip.Y), EPSILON);
      assertEquals(at(face, vertex, QuadClip.X), at(moved, vertex, QuadClip.X), EPSILON);
      assertEquals(at(face, vertex, QuadClip.V), at(moved, vertex, QuadClip.V), EPSILON);
    }
    assertEquals(1f, at(face, 0, QuadClip.Y), EPSILON);
  }

  @Test
  @DisplayName("a face cut across its width keeps its height and moves its texture with the cut")
  void aFaceCutAcrossItsWidthMovesItsTexture() {
    final int[] clipped = QuadClip.clip(southFace(), Direction.Axis.X, 0.25f, 1f).orElseThrow();

    assertEquals(0.25f, at(clipped, 0, QuadClip.X), EPSILON);
    assertEquals(0.25f, at(clipped, 0, QuadClip.U), EPSILON);
    assertEquals(1f, at(clipped, 0, QuadClip.Y), EPSILON);
    assertEquals(0.25f, at(clipped, 1, QuadClip.X), EPSILON);
    assertEquals(0f, at(clipped, 1, QuadClip.Y), EPSILON);
    assertEquals(1f, at(clipped, 2, QuadClip.X), EPSILON);
    assertEquals(1f, at(clipped, 2, QuadClip.U), EPSILON);
  }

  @Test
  @DisplayName("a face wholly outside a cut across its width is dropped")
  void aFaceOutsideACutAcrossIsDropped() {
    assertTrue(QuadClip.clip(southFace(), Direction.Axis.Z, 0f, 0.5f).isEmpty());
  }
}
