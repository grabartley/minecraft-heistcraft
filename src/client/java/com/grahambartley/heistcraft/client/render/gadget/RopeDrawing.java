package com.grahambartley.heistcraft.client.render.gadget;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

final class RopeDrawing {

  private static final Identifier TEXTURE =
      Identifier.ofVanilla("textures/block/stripped_oak_log.png");
  private static final double HALF_WIDTH = 0.025;
  private static final double NEARLY_UPRIGHT = 0.99;
  private static final float TEXELS = 2.0f / 16.0f;
  private static final double SEGMENT = 1.0;
  private static final double SHORTEST = 0.05;

  private RopeDrawing() {}

  static void draw(
      final World world,
      final Vec3d origin,
      final Vec3d from,
      final Vec3d to,
      final double sag,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers) {
    final double length = from.distanceTo(to);
    if (length < SHORTEST) {
      return;
    }
    final Vec3d along = to.subtract(from).normalize();
    final Vec3d side = side(along).multiply(HALF_WIDTH);
    final Vec3d up = side.crossProduct(along);
    final VertexConsumer buffer = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));
    final MatrixStack.Entry entry = matrices.peek();
    final int segments = Math.max(1, MathHelper.ceil(length / SEGMENT));
    for (int segment = 0; segment < segments; segment++) {
      final Vec3d near = point(from, to, sag, segment / (double) segments);
      final Vec3d far = point(from, to, sag, (segment + 1) / (double) segments);
      final int nearLight = light(world, origin.add(near));
      final int farLight = light(world, origin.add(far));
      final Vec3d[] ring = {
        side.add(up), up.subtract(side), side.add(up).negate(), side.subtract(up)
      };
      for (int face = 0; face < ring.length; face++) {
        final Vec3d a = ring[face];
        final Vec3d b = ring[(face + 1) % ring.length];
        final Vec3d normal = a.add(b).normalize();
        vertex(buffer, entry, near.add(a), 0.0f, 0.0f, normal, nearLight);
        vertex(buffer, entry, near.add(b), TEXELS, 0.0f, normal, nearLight);
        vertex(buffer, entry, far.add(b), TEXELS, 1.0f, normal, farLight);
        vertex(buffer, entry, far.add(a), 0.0f, 1.0f, normal, farLight);
      }
    }
  }

  static Vec3d side(final Vec3d along) {
    final Vec3d helper =
        Math.abs(along.y) > NEARLY_UPRIGHT ? new Vec3d(1.0, 0.0, 0.0) : new Vec3d(0.0, 1.0, 0.0);
    return along.crossProduct(helper).normalize();
  }

  static Vec3d point(final Vec3d from, final Vec3d to, final double sag, final double gone) {
    return from.lerp(to, gone).subtract(0.0, sag * 4.0 * gone * (1.0 - gone), 0.0);
  }

  private static int light(final World world, final Vec3d at) {
    return WorldRenderer.getLightmapCoordinates(world, BlockPos.ofFloored(at));
  }

  private static void vertex(
      final VertexConsumer buffer,
      final MatrixStack.Entry entry,
      final Vec3d at,
      final float u,
      final float v,
      final Vec3d normal,
      final int light) {
    buffer
        .vertex(entry, (float) at.x, (float) at.y, (float) at.z)
        .color(255, 255, 255, 255)
        .texture(u, v)
        .overlay(OverlayTexture.DEFAULT_UV)
        .light(light)
        .normal(entry, (float) normal.x, (float) normal.y, (float) normal.z);
  }
}
