package com.grahambartley.heistcraft.client.render.enemy;

import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import java.util.Optional;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class CountingOrderRenderer<T extends CountingOrderEntity>
    extends MobEntityRenderer<T, CountingOrderModel<T>> {

  private static final double CROUCH_DIP = 0.3;

  private final Identifier texture;

  public CountingOrderRenderer(
      final EntityRendererFactory.Context context,
      final CountingOrderModel<T> model,
      final float shadowRadius,
      final Identifier texture) {
    super(context, model, shadowRadius);
    this.texture = texture;
  }

  @Override
  public boolean shouldRender(
      final T entity, final Frustum frustum, final double x, final double y, final double z) {
    return !isOnOwnShoulder(entity) && super.shouldRender(entity, frustum, x, y, z);
  }

  @Override
  public Vec3d getPositionOffset(final T entity, final float tickDelta) {
    return carrier(entity)
        .map(
            carrier ->
                carrier
                    .getLerpedPos(tickDelta)
                    .subtract(entity.getLerpedPos(tickDelta))
                    .subtract(0.0, carrier.isInSneakingPose() ? CROUCH_DIP : 0.0, 0.0))
        .orElseGet(() -> super.getPositionOffset(entity, tickDelta));
  }

  @Override
  protected void setupTransforms(
      final T entity,
      final MatrixStack matrices,
      final float animationProgress,
      final float bodyYaw,
      final float tickDelta,
      final float scale) {
    final float yaw =
        carrier(entity)
            .map(
                carrier ->
                    MathHelper.lerpAngleDegrees(tickDelta, carrier.prevBodyYaw, carrier.bodyYaw))
            .orElse(bodyYaw);
    super.setupTransforms(entity, matrices, animationProgress, yaw, tickDelta, scale);
  }

  @Override
  protected float getShadowRadius(final T entity) {
    return entity.isCarried() ? 0.0f : super.getShadowRadius(entity);
  }

  @Override
  protected float getLyingAngle(final T entity) {
    return getModel().authorsItsDeath() ? 0.0f : super.getLyingAngle(entity);
  }

  @Override
  public Identifier getTexture(final T entity) {
    return texture;
  }

  private static boolean isOnOwnShoulder(final CountingOrderEntity entity) {
    final MinecraftClient client = MinecraftClient.getInstance();
    return entity.isCarried()
        && client.options.getPerspective().isFirstPerson()
        && client.getCameraEntity() != null
        && client.getCameraEntity().getId() == entity.carrierId();
  }

  private static Optional<LivingEntity> carrier(final CountingOrderEntity entity) {
    return entity.isCarried()
            && entity.getWorld().getEntityById(entity.carrierId()) instanceof LivingEntity carrier
        ? Optional.of(carrier)
        : Optional.empty();
  }
}
