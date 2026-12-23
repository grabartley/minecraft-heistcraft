package com.grahambartley.heistcraft.client.render.gadget;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.gadget.NetEntity;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

final class NetRenderer extends EntityRenderer<NetEntity> {

  private static final Identifier TEXTURE =
      Identifier.of(HeistCraft.MOD_ID, "textures/entity/net.png");
  private static final int CELLS = 6;
  private static final float SPIN_DEGREES = 14.0f;

  NetRenderer(final EntityRendererFactory.Context context) {
    super(context);
  }

  @Override
  public boolean shouldRender(
      final NetEntity net, final Frustum frustum, final double x, final double y, final double z) {
    return super.shouldRender(net, frustum, x, y, z)
        || net.shouldRender(x, y, z)
            && net.caught().filter(held -> frustum.isVisible(held.getBoundingBox())).isPresent();
  }

  @Override
  public void render(
      final NetEntity net,
      final float yaw,
      final float tickDelta,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final int light) {
    final VertexConsumer buffer = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE));
    matrices.push();
    if (net.caught().isPresent()) {
      final Entity held = net.caught().get();
      final Vec3d feet = held.getLerpedPos(tickDelta).subtract(net.getLerpedPos(tickDelta));
      matrices.translate(feet.x, feet.y, feet.z);
      final float bodyYaw = held.getBodyYaw();
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-bodyYaw));
      final NetSheet sheet = NetSheet.draped(held.getWidth(), held.getHeight());
      draw(sheet, buffer, matrices.peek(), light);
    } else if (!net.holdsSomething()) {
      final float age = net.age + tickDelta;
      matrices.multiply(
          PointedPropRenderer.pointing(
              PointedPropRenderer.heading(net.stuckFacing(), net.getVelocity())));
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(age * SPIN_DEGREES));
      draw(NetSheet.flying(age), buffer, matrices.peek(), light);
    }
    matrices.pop();
    super.render(net, yaw, tickDelta, matrices, consumers, light);
  }

  private static void draw(
      final NetSheet sheet,
      final VertexConsumer buffer,
      final MatrixStack.Entry entry,
      final int light) {
    for (int row = 0; row < CELLS; row++) {
      for (int column = 0; column < CELLS; column++) {
        final Vec3d a = sheet.at(share(column), share(row));
        final Vec3d b = sheet.at(share(column + 1), share(row));
        final Vec3d c = sheet.at(share(column + 1), share(row + 1));
        final Vec3d d = sheet.at(share(column), share(row + 1));
        final Vec3d normal = c.subtract(a).crossProduct(d.subtract(b)).normalize();
        vertex(buffer, entry, a, column, row, normal, light);
        vertex(buffer, entry, b, column + 1, row, normal, light);
        vertex(buffer, entry, c, column + 1, row + 1, normal, light);
        vertex(buffer, entry, d, column, row + 1, normal, light);
      }
    }
  }

  private static double share(final int cell) {
    return MathHelper.map(cell, 0, CELLS, -1.0, 1.0);
  }

  private static void vertex(
      final VertexConsumer buffer,
      final MatrixStack.Entry entry,
      final Vec3d at,
      final int column,
      final int row,
      final Vec3d normal,
      final int light) {
    buffer
        .vertex(entry, (float) at.x, (float) at.y, (float) at.z)
        .color(255, 255, 255, 255)
        .texture(column, row)
        .overlay(OverlayTexture.DEFAULT_UV)
        .light(light)
        .normal(entry, (float) normal.x, (float) normal.y, (float) normal.z);
  }

  @Override
  public Identifier getTexture(final NetEntity net) {
    return TEXTURE;
  }
}
