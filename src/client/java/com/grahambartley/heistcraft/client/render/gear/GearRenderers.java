package com.grahambartley.heistcraft.client.render.gear;

import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.AbstractHorseEntityRenderer;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.HorseEntityModel;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.entity.passive.AbstractHorseEntity;

public final class GearRenderers {

  private static final int MASK_LAYER = 0;
  private static final int UNTINTED = 0xFFFFFFFF;

  private GearRenderers() {}

  public static void register() {
    EntityRendererRegistry.register(HeistGear.noisemakerEntity(), FlyingItemEntityRenderer::new);
    EntityRendererRegistry.register(
        HeistGear.thrownCaltropsEntity(), FlyingItemEntityRenderer::new);
    EntityRendererRegistry.register(HeistGear.caltropsEntity(), CaltropsRenderer::new);
    EntityRendererRegistry.register(HeistGear.grappleHookEntity(), GrappleHookRenderer::new);
    EntityRendererRegistry.register(
        HeistGear.breachingChargeEntity(), BreachingChargeRenderer::new);
    EntityModelLayerRegistry.registerModelLayer(
        SaddlebagsModel.LAYER, SaddlebagsModel::getTexturedModelData);
    LivingEntityFeatureRendererRegistrationCallback.EVENT.register(
        (type, renderer, helper, context) -> {
          if (renderer instanceof AbstractHorseEntityRenderer<?, ?> horseRenderer) {
            helper.register(saddlebags(horseRenderer, context.getPart(SaddlebagsModel.LAYER)));
          }
        });
    ColorProviderRegistry.ITEM.register(
        (stack, layer) ->
            layer == MASK_LAYER
                ? DyedColorComponent.getColor(stack, DyedColorComponent.DEFAULT_COLOR)
                : UNTINTED,
        HeistGear.heistMask());
  }

  private static <T extends AbstractHorseEntity, M extends HorseEntityModel<T>>
      FeatureRenderer<T, M> saddlebags(
          final AbstractHorseEntityRenderer<T, M> renderer, final ModelPart bags) {
    return new SaddlebagsFeatureRenderer<>(renderer, bags);
  }
}
