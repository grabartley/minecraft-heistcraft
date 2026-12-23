package com.grahambartley.heistcraft.client.render.thrown;

import com.grahambartley.heistcraft.thrown.ThrownPropEntity;
import com.grahambartley.heistcraft.thrown.ThrownSpin;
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
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class ThrownPropRenderer<T extends ThrownPropEntity> extends EntityRenderer<T> {

  public static final float SIZE = 0.35f;
  private static final float HIDDEN_NEAR_CAMERA = 12.25f;
  private static final int HIDDEN_TICKS = 2;
  private static final Vector3f UP = new Vector3f(0.0f, 1.0f, 0.0f);

  private final ItemRenderer items;
  private final float size;

  public ThrownPropRenderer(final EntityRendererFactory.Context context) {
    this(context, SIZE);
  }

  public ThrownPropRenderer(final EntityRendererFactory.Context context, final float size) {
    super(context);
    this.size = size;
    items = context.getItemRenderer();
  }

  @Override
  public void render(
      final T prop,
      final float yaw,
      final float tickDelta,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final int light) {
    if (prop.age < HIDDEN_TICKS
        && dispatcher.camera.getFocusedEntity().squaredDistanceTo(prop) < HIDDEN_NEAR_CAMERA) {
      return;
    }
    final ItemStack stack = prop.getStack();
    final BakedModel model = items.getModel(stack, prop.getWorld(), null, prop.getId());
    final PropShape shape = PropDrawing.shapeOf(model);
    if (shape.empty()) {
      return;
    }
    final float scale = size / shape.longest();
    final Optional<Vec3d> stuck = prop.stuckFacing();
    final Vector3f out = stuck.map(Vec3d::toVector3f).orElse(UP);
    final Quaternionf turn =
        stuck.isPresent()
            ? new Quaternionf().rotationTo(UP, out)
            : tumbling(prop.spin(), prop.liesOnItsSide(), shape.girth() * scale, tickDelta);
    final float sunk = stuck.isPresent() ? (float) prop.sunkIn() : 0.0f;
    final float lift = -shape.reach(turn, scale, out) - sunk;
    matrices.push();
    matrices.translate(out.x * lift, out.y * lift, out.z * lift);
    matrices.multiply(turn);
    PropDrawing.drawCentred(items, stack, model, shape, scale, matrices, consumers, light);
    matrices.pop();
    super.render(prop, yaw, tickDelta, matrices, consumers, light);
  }

  static Quaternionf tumbling(
      final ThrownSpin spin, final boolean onItsSide, final float radius, final float tickDelta) {
    final Quaternionf turn =
        new Quaternionf()
            .rotationY(-spin.yaw() * MathHelper.RADIANS_PER_DEGREE)
            .rotateX((float) spin.turned(tickDelta, radius));
    return onItsSide ? turn.rotateZ(MathHelper.HALF_PI) : turn;
  }

  @Override
  public Identifier getTexture(final T prop) {
    return SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE;
  }
}
