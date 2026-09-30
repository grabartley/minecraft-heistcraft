package com.grahambartley.moredoors.client.render;

import java.util.Optional;

public final class QuadClip {

  public static final int VERTICES = 4;
  public static final int X = 0;
  public static final int Y = 1;
  public static final int Z = 2;
  public static final int U = 4;
  public static final int V = 5;

  private static final float EPSILON = 1.0e-5f;

  private QuadClip() {}

  public static Optional<int[]> clip(final int[] vertexData, final float low, final float high) {
    final int stride = vertexData.length / VERTICES;
    float bottom = Float.POSITIVE_INFINITY;
    float top = Float.NEGATIVE_INFINITY;
    for (int vertex = 0; vertex < VERTICES; vertex++) {
      final float y = read(vertexData, stride, vertex, Y);
      bottom = Math.min(bottom, y);
      top = Math.max(top, y);
    }
    if (top < low - EPSILON || bottom > high + EPSILON) {
      return Optional.empty();
    }
    if (top > bottom && (top <= low + EPSILON || bottom >= high - EPSILON)) {
      return Optional.empty();
    }
    if (bottom >= low - EPSILON && top <= high + EPSILON) {
      return Optional.of(vertexData);
    }
    final int[] clipped = vertexData.clone();
    for (int vertex = 0; vertex < VERTICES; vertex++) {
      final float y = read(vertexData, stride, vertex, Y);
      final float held = Math.max(low, Math.min(high, y));
      if (held != y) {
        moveAlongEdge(vertexData, clipped, stride, vertex, held);
      }
    }
    return Optional.of(clipped);
  }

  public static int[] movedTo(final int[] vertexData, final float y) {
    final int stride = vertexData.length / VERTICES;
    final int[] moved = vertexData.clone();
    for (int vertex = 0; vertex < VERTICES; vertex++) {
      write(moved, stride, vertex, Y, y);
    }
    return moved;
  }

  private static void moveAlongEdge(
      final int[] source,
      final int[] target,
      final int stride,
      final int vertex,
      final float held) {
    final float y = read(source, stride, vertex, Y);
    final int partner = verticalPartner(source, stride, vertex);
    final float partnerY = read(source, stride, partner, Y);
    final float along = (held - y) / (partnerY - y);
    for (final int element : new int[] {X, Z, U, V}) {
      final float from = read(source, stride, vertex, element);
      final float to = read(source, stride, partner, element);
      write(target, stride, vertex, element, from + (to - from) * along);
    }
    write(target, stride, vertex, Y, held);
  }

  private static int verticalPartner(final int[] data, final int stride, final int vertex) {
    final float y = read(data, stride, vertex, Y);
    final int previous = (vertex + VERTICES - 1) % VERTICES;
    final int next = (vertex + 1) % VERTICES;
    return Math.abs(read(data, stride, next, Y) - y)
            >= Math.abs(read(data, stride, previous, Y) - y)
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
