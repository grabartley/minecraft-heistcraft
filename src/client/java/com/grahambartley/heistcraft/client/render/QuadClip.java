package com.grahambartley.heistcraft.client.render;

import java.util.Optional;
import net.minecraft.util.math.Direction;

public final class QuadClip {

  public static final int VERTICES = 4;
  public static final int X = 0;
  public static final int Y = 1;
  public static final int Z = 2;
  public static final int U = 4;
  public static final int V = 5;

  private static final int[] CARRIED = {X, Y, Z, U, V};
  private static final float EPSILON = 1.0e-5f;

  private QuadClip() {}

  public static Optional<int[]> clip(
      final int[] vertexData, final Direction.Axis axis, final float low, final float high) {
    final int element = elementOf(axis);
    final int stride = vertexData.length / VERTICES;
    float least = Float.POSITIVE_INFINITY;
    float most = Float.NEGATIVE_INFINITY;
    for (int vertex = 0; vertex < VERTICES; vertex++) {
      final float at = read(vertexData, stride, vertex, element);
      least = Math.min(least, at);
      most = Math.max(most, at);
    }
    if (most < low - EPSILON || least > high + EPSILON) {
      return Optional.empty();
    }
    if (most > least && (most <= low + EPSILON || least >= high - EPSILON)) {
      return Optional.empty();
    }
    if (least >= low - EPSILON && most <= high + EPSILON) {
      return Optional.of(vertexData);
    }
    final int[] clipped = vertexData.clone();
    for (int vertex = 0; vertex < VERTICES; vertex++) {
      final float at = read(vertexData, stride, vertex, element);
      final float held = Math.max(low, Math.min(high, at));
      if (held != at) {
        moveAlongEdge(vertexData, clipped, stride, vertex, element, held);
      }
    }
    return Optional.of(clipped);
  }

  public static int[] movedTo(final int[] vertexData, final Direction.Axis axis, final float at) {
    final int element = elementOf(axis);
    final int stride = vertexData.length / VERTICES;
    final int[] moved = vertexData.clone();
    for (int vertex = 0; vertex < VERTICES; vertex++) {
      write(moved, stride, vertex, element, at);
    }
    return moved;
  }

  private static int elementOf(final Direction.Axis axis) {
    return switch (axis) {
      case X -> X;
      case Y -> Y;
      case Z -> Z;
    };
  }

  private static void moveAlongEdge(
      final int[] source,
      final int[] target,
      final int stride,
      final int vertex,
      final int axisElement,
      final float held) {
    final float at = read(source, stride, vertex, axisElement);
    final int partner = partnerAlong(source, stride, vertex, axisElement);
    final float partnerAt = read(source, stride, partner, axisElement);
    final float along = (held - at) / (partnerAt - at);
    for (final int element : CARRIED) {
      if (element == axisElement) {
        continue;
      }
      final float from = read(source, stride, vertex, element);
      final float to = read(source, stride, partner, element);
      write(target, stride, vertex, element, from + (to - from) * along);
    }
    write(target, stride, vertex, axisElement, held);
  }

  private static int partnerAlong(
      final int[] data, final int stride, final int vertex, final int element) {
    final float at = read(data, stride, vertex, element);
    final int previous = (vertex + VERTICES - 1) % VERTICES;
    final int next = (vertex + 1) % VERTICES;
    return Math.abs(read(data, stride, next, element) - at)
            >= Math.abs(read(data, stride, previous, element) - at)
        ? next
        : previous;
  }

  private static float read(
      final int[] data, final int stride, final int vertex, final int element) {
    return Float.intBitsToFloat(data[vertex * stride + element]);
  }

  private static void write(
      final int[] data, final int stride, final int vertex, final int element, final float value) {
    data[vertex * stride + element] = Float.floatToRawIntBits(value);
  }
}
