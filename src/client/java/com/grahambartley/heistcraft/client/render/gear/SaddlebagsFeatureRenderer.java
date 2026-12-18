package com.grahambartley.heistcraft.client.render.gear;

import com.grahambartley.heistcraft.mixin.client.HorseModelBodyAccessor;
import com.grahambartley.heistcraft.vault.kit.gear.SaddlebagMount;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.HorseEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.passive.AbstractHorseEntity;

public class SaddlebagsFeatureRenderer<T extends AbstractHorseEntity, M extends HorseEntityModel<T>>
    extends FeatureRenderer<T, M> {

  private final ModelPart bags;

  public SaddlebagsFeatureRenderer(
      final FeatureRendererContext<T, M> context, final ModelPart bags) {
    super(context);
    this.bags = bags;
  }

  @Override
  public void render(
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final int light,
      final T horse,
      final float limbAngle,
      final float limbDistance,
      final float tickDelta,
      final float animationProgress,
      final float headYaw,
      final float headPitch) {
    if (!(horse instanceof SaddlebagMount mount) || mount.heistcraft$saddlebags().isEmpty()) {
      return;
    }
    matrices.push();
    ((HorseModelBodyAccessor) getContextModel()).heistCraft$body().rotate(matrices);
    bags.render(
        matrices,
        consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(SaddlebagsModel.TEXTURE)),
        light,
        LivingEntityRenderer.getOverlay(horse, 0.0f));
    matrices.pop();
  }
}
