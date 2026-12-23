package com.grahambartley.heistcraft.client.render.gadget;

import com.grahambartley.heistcraft.gadget.HarpoonEntity;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

final class HarpoonRenderer extends PointedPropRenderer<HarpoonEntity> {

  private static final float LENGTH = 1.2f;
  private static final double SAG = 0.25;

  HarpoonRenderer(final EntityRendererFactory.Context context) {
    super(context, LENGTH);
  }

  @Override
  public boolean shouldRender(
      final HarpoonEntity harpoon,
      final Frustum frustum,
      final double x,
      final double y,
      final double z) {
    return super.shouldRender(harpoon, frustum, x, y, z)
        || harpoon.shouldRender(x, y, z) && frustum.isVisible(roped(harpoon));
  }

  private static Box roped(final HarpoonEntity harpoon) {
    final Box box = harpoon.getBoundingBox();
    if (harpoon.strung()) {
      return box.stretch(harpoon.rope());
    }
    final Entity shooter = harpoon.tethered() ? harpoon.getOwner() : null;
    return shooter == null ? box : box.union(shooter.getBoundingBox());
  }

  @Override
  public void render(
      final HarpoonEntity harpoon,
      final float yaw,
      final float tickDelta,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final int light) {
    super.render(harpoon, yaw, tickDelta, matrices, consumers, light);
    final Vec3d origin = harpoon.getLerpedPos(tickDelta);
    if (harpoon.strung()) {
      final Vec3d start = harpoon.ropePoint().subtract(origin);
      final Vec3d middle = start.add(harpoon.rope().multiply(0.5));
      RopeDrawing.draw(harpoon.getWorld(), origin, start, middle, 0.0, matrices, consumers);
      return;
    }
    final Entity shooter = harpoon.tethered() ? harpoon.getOwner() : null;
    if (shooter != null) {
      final Vec3d hand = shooter.getLeashPos(tickDelta).subtract(origin);
      final Vec3d tail =
          heading(harpoon.stuckFacing(), harpoon.getVelocity()).multiply(-LENGTH / 2.0);
      RopeDrawing.draw(harpoon.getWorld(), origin, tail, hand, SAG, matrices, consumers);
    }
  }
}
