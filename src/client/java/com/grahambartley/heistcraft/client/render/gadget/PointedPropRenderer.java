package com.grahambartley.heistcraft.client.render.gadget;

import com.grahambartley.heistcraft.client.render.thrown.PropDrawing;
import com.grahambartley.heistcraft.client.render.thrown.PropShape;
import com.grahambartley.heistcraft.thrown.ThrownPropEntity;
import java.util.Optional;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;

class PointedPropRenderer<T extends ThrownPropEntity> extends EntityRenderer<T> {

  private static final Vector3f POINT = new Vector3f(0.0f, 1.0f, 0.0f);
  private static final Vec3d DOWN = new Vec3d(0.0, -1.0, 0.0);
  private static final double STILL = 1.0e-6;
  private static final double HIDDEN_NEAR_CAMERA = 2.25;

  private final ItemRenderer items;
  private final float length;

  PointedPropRenderer(final EntityRendererFactory.Context context, final float length) {
    super(context);
    this.items = context.getItemRenderer();
    this.length = length;
  }

  @Override
  public void render(
      final T prop,
      final float yaw,
      final float tickDelta,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final int light) {
    if (prop.stuckFacing().isPresent()
        || dispatcher.camera.getPos().squaredDistanceTo(prop.getLerpedPos(tickDelta))
            > HIDDEN_NEAR_CAMERA) {
      drawProp(prop, matrices, consumers, light);
    }
    super.render(prop, yaw, tickDelta, matrices, consumers, light);
  }

  private void drawProp(
      final T prop,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final int light) {
    final ItemStack stack = prop.getStack();
    final BakedModel model = items.getModel(stack, prop.getWorld(), null, prop.getId());
    final PropShape shape = PropDrawing.shapeOf(model);
    if (shape.empty()) {
      return;
    }
    final float scale = length / shape.longest();
    final Quaternionf turn = pointing(heading(prop.stuckFacing(), prop.getVelocity()));
    matrices.push();
    if (prop.stuckFacing().isPresent()) {
      final Vector3f out = prop.stuckFacing().get().toVector3f();
      final float lift = -shape.reach(turn, scale, out) - (float) prop.sunkIn();
      matrices.translate(out.x * lift, out.y * lift, out.z * lift);
    }
    matrices.multiply(turn);
    PropDrawing.drawCentred(items, stack, model, shape, scale, matrices, consumers, light);
    matrices.pop();
  }

  static Vec3d heading(final Optional<Vec3d> stuckFacing, final Vec3d velocity) {
    return stuckFacing
        .map(Vec3d::negate)
        .orElseGet(() -> velocity.lengthSquared() < STILL ? DOWN : velocity.normalize());
  }

  static Quaternionf pointing(final Vec3d heading) {
    return new Quaternionf().rotationTo(POINT, heading.toVector3f());
  }

  @Override
  public Identifier getTexture(final T prop) {
    return SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE;
  }
}
