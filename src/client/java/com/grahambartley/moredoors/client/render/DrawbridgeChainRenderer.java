package com.grahambartley.moredoors.client.render;

import com.grahambartley.moredoors.structure.DoorStructure;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public final class DrawbridgeChainRenderer {

  public static final double SIDE_INSET = 2.0 / 16.0;
  public static final double EYE_DROP = 2.0 / 16.0;
  public static final float HALF_WIDTH = 1.5f / 16.0f;

  private static final Identifier CHAIN = Identifier.ofVanilla("block/chain");
  private static final float FIRST_FACE_END = 3.0f / 16.0f;
  private static final float SECOND_FACE_END = 6.0f / 16.0f;

  private DrawbridgeChainRenderer() {}

  public static ChainSpan spanFor(
      final DoorStructure structure, final LeafSwing leaf, final double swing, final boolean last) {
    final Vec3d along = Vec3d.of(structure.widthDirection().getVector());
    final double side = last ? structure.width() - 0.5 - SIDE_INSET : SIDE_INSET - 0.5;
    final Vec3d eyeShut =
        leaf.opening()
            .hinge()
            .pivot()
            .add(along.multiply(side))
            .add(0.0, structure.height() - EYE_DROP, 0.0);
    return new ChainSpan(leaf.swing(eyeShut, swing), eyeShut.add(0.0, EYE_DROP, 0.0));
  }

  public static void render(
      final DoorStructure structure,
      final LeafSwing leaf,
      final double swing,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final int light) {
    final Sprite sprite =
        MinecraftClient.getInstance()
            .getSpriteAtlas(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE)
            .apply(CHAIN);
    final VertexConsumer buffer =
        consumers.getBuffer(
            RenderLayer.getEntityCutoutNoCull(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE));
    draw(spanFor(structure, leaf, swing, false), sprite, buffer, matrices, light);
    draw(spanFor(structure, leaf, swing, true), sprite, buffer, matrices, light);
  }

  private static void draw(
      final ChainSpan span,
      final Sprite sprite,
      final VertexConsumer buffer,
      final MatrixStack matrices,
      final int light) {
    if (!span.isDrawn()) {
      return;
    }
    final Vec3d direction = span.direction();
    final Vec3d sideways = direction.crossProduct(new Vec3d(0.0, 0.0, 1.0)).normalize();
    final Vec3d second = direction.crossProduct(sideways).normalize();
    Vec3d from = span.moving();
    for (final double link : span.links()) {
      final Vec3d to = from.add(direction.multiply(link));
      strip(from, to, sideways, link, 0.0f, FIRST_FACE_END, sprite, buffer, matrices, light);
      strip(
          from, to, second, link, FIRST_FACE_END, SECOND_FACE_END, sprite, buffer, matrices, light);
      from = to;
    }
  }

  private static void strip(
      final Vec3d from,
      final Vec3d to,
      final Vec3d across,
      final double link,
      final float uFrom,
      final float uTo,
      final Sprite sprite,
      final VertexConsumer buffer,
      final MatrixStack matrices,
      final int light) {
    final Vec3d half = across.multiply(HALF_WIDTH);
    final float u0 = sprite.getFrameU(uFrom);
    final float u1 = sprite.getFrameU(uTo);
    final float v0 = sprite.getFrameV(0.0f);
    final float v1 = sprite.getFrameV((float) link);
    corner(from.subtract(half), u0, v0, buffer, matrices, light);
    corner(from.add(half), u1, v0, buffer, matrices, light);
    corner(to.add(half), u1, v1, buffer, matrices, light);
    corner(to.subtract(half), u0, v1, buffer, matrices, light);
  }

  private static void corner(
      final Vec3d at,
      final float u,
      final float v,
      final VertexConsumer buffer,
      final MatrixStack matrices,
      final int light) {
    buffer
        .vertex(matrices.peek().getPositionMatrix(), (float) at.x, (float) at.y, (float) at.z)
        .color(255, 255, 255, 255)
        .texture(u, v)
        .overlay(OverlayTexture.DEFAULT_UV)
        .light(light)
        .normal(matrices.peek(), 0.0f, 1.0f, 0.0f);
  }
}
