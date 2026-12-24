package com.grahambartley.heistcraft.client.render.gear;

import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.type.DyedColorComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public final class ClothLook implements ArmorRenderer {

  private static final int DYED_LAYER = 0;
  private static final int UNTINTED = 0xFFFFFFFF;

  private final int undyed;
  private BipedEntityModel<LivingEntity> model;

  private ClothLook(final int undyed) {
    this.undyed = undyed;
  }

  public static void register(final Item item, final int undyed) {
    ArmorRenderer.register(new ClothLook(undyed), item);
    tintIcon(item, undyed);
  }

  static void tintIcon(final Item item, final int undyed) {
    ColorProviderRegistry.ITEM.register((stack, layer) -> tint(stack, layer, undyed), item);
  }

  private static int tint(final ItemStack stack, final int layer, final int undyed) {
    return layer == DYED_LAYER ? DyedColorComponent.getColor(stack, undyed) : UNTINTED;
  }

  private BipedEntityModel<LivingEntity> armourModel() {
    if (model == null) {
      model =
          new BipedEntityModel<>(
              MinecraftClient.getInstance()
                  .getEntityModelLoader()
                  .getModelPart(EntityModelLayers.PLAYER_OUTER_ARMOR));
    }
    return model;
  }

  @Override
  public void render(
      final MatrixStack matrices,
      final VertexConsumerProvider vertexConsumers,
      final ItemStack stack,
      final LivingEntity entity,
      final EquipmentSlot slot,
      final int light,
      final BipedEntityModel<LivingEntity> contextModel) {
    final BipedEntityModel<LivingEntity> worn = armourModel();
    contextModel.copyBipedStateTo(worn);
    worn.setVisible(false);
    if (slot == EquipmentSlot.HEAD) {
      worn.head.visible = true;
      worn.hat.visible = true;
    } else {
      worn.body.visible = true;
      worn.leftArm.visible = true;
      worn.rightArm.visible = true;
    }
    for (final ArmorMaterial.Layer layer :
        ((ArmorItem) stack.getItem()).getMaterial().value().layers()) {
      worn.render(
          matrices,
          vertexConsumers.getBuffer(RenderLayer.getArmorCutoutNoCull(layer.getTexture(false))),
          light,
          OverlayTexture.DEFAULT_UV,
          layer.isDyeable() ? tint(stack, DYED_LAYER, undyed) : UNTINTED);
    }
    if (stack.hasGlint()) {
      worn.render(
          matrices,
          vertexConsumers.getBuffer(RenderLayer.getArmorEntityGlint()),
          light,
          OverlayTexture.DEFAULT_UV);
    }
  }
}
