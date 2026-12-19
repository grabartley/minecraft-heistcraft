package com.grahambartley.heistcraft.client.render.explosive;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class PropShape {

  private static final int VERTICES = 4;
  private static final long QUAD_SEED = 42L;

  private final float[] points;
  private final Vector3f centre;
  private final Vector3f size;

  private PropShape(final float[] points, final Vector3f centre, final Vector3f size) {
    this.points = points;
    this.centre = centre;
    this.size = size;
  }

  public static PropShape of(final BakedModel model) {
    final List<BakedQuad> quads = new ArrayList<>();
    final Random random = Random.create(QUAD_SEED);
    for (final Direction side : Direction.values()) {
      quads.addAll(model.getQuads(null, side, random));
    }
    quads.addAll(model.getQuads(null, null, random));
    final float[] corners = new float[quads.size() * VERTICES * 3];
    int at = 0;
    for (final BakedQuad quad : quads) {
      final int[] data = quad.getVertexData();
      final int stride = data.length / VERTICES;
      for (int vertex = 0; vertex < VERTICES; vertex++) {
        for (int axis = 0; axis < 3; axis++) {
          corners[at++] = Float.intBitsToFloat(data[vertex * stride + axis]);
        }
      }
    }
    return of(corners);
  }

  public static PropShape of(final float[] corners) {
    if (corners.length == 0) {
      return new PropShape(corners, new Vector3f(0.5f), new Vector3f());
    }
    final Vector3f least = new Vector3f(Float.POSITIVE_INFINITY);
    final Vector3f most = new Vector3f(Float.NEGATIVE_INFINITY);
    for (int at = 0; at < corners.length; at += 3) {
      final Vector3f corner = new Vector3f(corners[at], corners[at + 1], corners[at + 2]);
      least.min(corner);
      most.max(corner);
    }
    final Vector3f centre = new Vector3f(least).add(most).mul(0.5f);
    final float[] centred = new float[corners.length];
    for (int at = 0; at < corners.length; at += 3) {
      centred[at] = corners[at] - centre.x;
      centred[at + 1] = corners[at + 1] - centre.y;
      centred[at + 2] = corners[at + 2] - centre.z;
    }
    return new PropShape(centred, centre, new Vector3f(most).sub(least));
  }

  public boolean empty() {
    return points.length == 0;
  }

  public Vector3fc centre() {
    return centre;
  }

  public float longest() {
    return Math.max(size.x, Math.max(size.y, size.z));
  }

  public float girth() {
    return Math.max(size.x, size.z) / 2.0f;
  }

  public float reach(final Quaternionfc turn, final float scale, final Vector3fc along) {
    float least = Float.POSITIVE_INFINITY;
    final Vector3f point = new Vector3f();
    for (int at = 0; at < points.length; at += 3) {
      point.set(points[at], points[at + 1], points[at + 2]).mul(scale).rotate(turn);
      least = Math.min(least, point.dot(along));
    }
    return least;
  }
}
