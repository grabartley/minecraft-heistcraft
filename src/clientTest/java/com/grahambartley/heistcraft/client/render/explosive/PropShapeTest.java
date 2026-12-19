package com.grahambartley.heistcraft.client.render.explosive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.util.math.Direction;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PropShapeTest {

  private static final float EPSILON = 1.0e-5f;
  private static final int STRIDE = 8;
  private static final Vector3f UP = new Vector3f(0.0f, 1.0f, 0.0f);

  private static final float[] CAN = {
    0.4f, 0.1f, 0.45f,
    0.6f, 0.1f, 0.55f,
    0.4f, 0.7f, 0.45f,
    0.6f, 0.7f, 0.55f
  };

  @Test
  @DisplayName("the centre is the middle of the corners' bounds")
  void centre() {
    final PropShape shape = PropShape.of(CAN);

    assertEquals(0.5f, shape.centre().x(), EPSILON);
    assertEquals(0.4f, shape.centre().y(), EPSILON);
    assertEquals(0.5f, shape.centre().z(), EPSILON);
  }

  @Test
  @DisplayName("the longest side is the biggest of the three extents")
  void longest() {
    assertEquals(0.6f, PropShape.of(CAN).longest(), EPSILON);
  }

  @Test
  @DisplayName("the girth is half the wider of its two flat extents")
  void girth() {
    assertEquals(0.1f, PropShape.of(CAN).girth(), EPSILON);
  }

  @Test
  @DisplayName("upright, the lowest point sits half its height below the centre, scaled")
  void reachUpright() {
    assertEquals(-0.6f, PropShape.of(CAN).reach(new Quaternionf(), 2.0f, UP), EPSILON);
  }

  @Test
  @DisplayName("laid on its side, the lowest point is half its width below the centre")
  void reachOnItsSide() {
    final Quaternionf onItsSide = new Quaternionf().rotationZ((float) (Math.PI / 2));

    assertEquals(-0.1f, PropShape.of(CAN).reach(onItsSide, 1.0f, UP), EPSILON);
  }

  @Test
  @DisplayName("against a wall, the reach is measured along the wall's normal")
  void reachAlongANormal() {
    final Vector3f east = new Vector3f(1.0f, 0.0f, 0.0f);
    final Quaternionf ontoEast = new Quaternionf().rotationTo(UP, east);

    assertEquals(-0.3f, PropShape.of(CAN).reach(ontoEast, 1.0f, east), EPSILON);
  }

  @Test
  @DisplayName("a model with no faces is empty")
  void empty() {
    assertTrue(PropShape.of(new float[0]).empty());
  }

  @Test
  @DisplayName("a baked model's shape is read from the corners of every face it draws")
  void ofBakedModel() {
    final BakedModel model = mock(BakedModel.class);
    when(model.getQuads(isNull(), any(Direction.class), any())).thenReturn(List.of());
    when(model.getQuads(isNull(), eq(Direction.UP), any()))
        .thenReturn(List.of(quad(0.2f, 0.9f, 0.3f, 0.6f, 0.9f, 0.5f)));
    when(model.getQuads(isNull(), isNull(), any()))
        .thenReturn(List.of(quad(0.2f, 0.1f, 0.3f, 0.6f, 0.1f, 0.5f)));

    final PropShape shape = PropShape.of(model);

    assertEquals(0.4f, shape.centre().x(), EPSILON);
    assertEquals(0.5f, shape.centre().y(), EPSILON);
    assertEquals(0.4f, shape.centre().z(), EPSILON);
    assertEquals(0.8f, shape.longest(), EPSILON);
  }

  private static BakedQuad quad(
      final float x0,
      final float y0,
      final float z0,
      final float x1,
      final float y1,
      final float z1) {
    final float[][] corners = {{x0, y0, z0}, {x0, y1, z1}, {x1, y1, z1}, {x1, y0, z0}};
    final int[] data = new int[corners.length * STRIDE];
    for (int vertex = 0; vertex < corners.length; vertex++) {
      for (int axis = 0; axis < 3; axis++) {
        data[vertex * STRIDE + axis] = Float.floatToRawIntBits(corners[vertex][axis]);
      }
    }
    return new BakedQuad(data, -1, Direction.UP, null, true);
  }
}
