package com.grahambartley.heistcraft.client.render.gear;

import com.grahambartley.heistcraft.vault.kit.gear.GrappleHookEntity;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class GrappleHookRenderer extends EntityRenderer<GrappleHookEntity> {

  private static final float HOOK_SIZE = 0.6f;
  private static final double HAND_HEIGHT = 0.75;
  private static final double HAND_SIDE = 0.35;
  private static final double ROPE_HALF_WIDTH = 0.03;
  private static final int ROPE_COLOR_R = 150;
  private static final int ROPE_COLOR_G = 118;
  private static final int ROPE_COLOR_B = 82;

  private final ItemRenderer items;

  public GrappleHookRenderer(final EntityRendererFactory.Context context) {
    super(context);
    items = context.getItemRenderer();
  }

  @Override
  public boolean shouldRender(
      final GrappleHookEntity hook,
      final Frustum frustum,
      final double x,
      final double y,
      final double z) {
    return true;
  }

  @Override
  public void render(
      final GrappleHookEntity hook,
      final float yaw,
      final float tickDelta,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final int light) {
    matrices.push();
    matrices.scale(HOOK_SIZE, HOOK_SIZE, HOOK_SIZE);
    items.renderItem(
        new ItemStack(HeistGear.grapplingHook()),
        ModelTransformationMode.GROUND,
        light,
        OverlayTexture.DEFAULT_UV,
        matrices,
        consumers,
        hook.getWorld(),
        hook.getId());
    matrices.pop();
    final Entity climber = hook.climber();
    if (climber != null) {
      rope(hook, climber, tickDelta, matrices, consumers, light);
    }
    super.render(hook, yaw, tickDelta, matrices, consumers, light);
  }

  private static void rope(
      final GrappleHookEntity hook,
      final Entity climber,
      final float tickDelta,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final int light) {
    final float bodyYaw =
        MathHelper.lerp(tickDelta, climber.prevYaw, climber.getYaw())
            * MathHelper.RADIANS_PER_DEGREE;
    final Vec3d hand =
        climber
            .getLerpedPos(tickDelta)
            .add(
                -MathHelper.cos(bodyYaw) * HAND_SIDE,
                climber.getHeight() * HAND_HEIGHT,
                -MathHelper.sin(bodyYaw) * HAND_SIDE);
    final Vec3d delta = hand.subtract(hook.getLerpedPos(tickDelta));
    final Vec3d along = delta.normalize();
    final Vec3d across = RopeStrip.across(along).multiply(ROPE_HALF_WIDTH);
    final Vec3d over = along.crossProduct(across).normalize().multiply(ROPE_HALF_WIDTH);
    final VertexConsumer strip = consumers.getBuffer(RenderLayer.getLeash());
    ribbon(strip, matrices.peek(), delta, across, light);
    ribbon(strip, matrices.peek(), delta, over, light);
  }

  private static void ribbon(
      final VertexConsumer strip,
      final MatrixStack.Entry entry,
      final Vec3d delta,
      final Vec3d side,
      final int light) {
    for (int i = 0; i <= RopeStrip.SEGMENTS; i++) {
      final Vec3d at = delta.multiply((double) i / RopeStrip.SEGMENTS);
      final float shade = RopeStrip.shade(i);
      final int r = (int) (ROPE_COLOR_R * shade);
      final int g = (int) (ROPE_COLOR_G * shade);
      final int b = (int) (ROPE_COLOR_B * shade);
      strip
          .vertex(entry, (float) (at.x + side.x), (float) (at.y + side.y), (float) (at.z + side.z))
          .color(r, g, b, 255)
          .light(light);
      strip
          .vertex(entry, (float) (at.x - side.x), (float) (at.y - side.y), (float) (at.z - side.z))
          .color(r, g, b, 255)
          .light(light);
    }
  }

  @Override
  public Identifier getTexture(final GrappleHookEntity hook) {
    return SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE;
  }
}
