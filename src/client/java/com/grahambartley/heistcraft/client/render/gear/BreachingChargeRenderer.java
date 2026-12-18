package com.grahambartley.heistcraft.client.render.gear;

import com.grahambartley.heistcraft.vault.kit.gear.BreachingChargeEntity;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;

public class BreachingChargeRenderer extends EntityRenderer<BreachingChargeEntity> {

  private static final float SIZE = 0.75f;
  private static final int FLASHING_FROM = 20;
  private static final int FLASH_TICKS = 4;
  private static final float SWELL = 0.08f;

  private final ItemRenderer items;

  public BreachingChargeRenderer(final EntityRendererFactory.Context context) {
    super(context);
    items = context.getItemRenderer();
  }

  @Override
  public void render(
      final BreachingChargeEntity charge,
      final float yaw,
      final float tickDelta,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final int light) {
    final Direction facing = charge.facing();
    final int fuse = charge.fuse();
    final boolean flash = fuse < FLASHING_FROM && fuse / FLASH_TICKS % 2 == 0;
    matrices.push();
    matrices.translate(0.0, charge.getHeight() / 2.0, 0.0);
    if (facing.getAxis().isHorizontal()) {
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-facing.asRotation()));
    } else {
      matrices.multiply(
          RotationAxis.POSITIVE_X.rotationDegrees(facing == Direction.UP ? -90.0f : 90.0f));
    }
    final float size = SIZE * (flash ? 1.0f + SWELL : 1.0f);
    matrices.scale(size, size, size);
    items.renderItem(
        new ItemStack(HeistGear.breachingCharge()),
        ModelTransformationMode.FIXED,
        light,
        flash ? OverlayTexture.packUv(OverlayTexture.getU(1.0f), 10) : OverlayTexture.DEFAULT_UV,
        matrices,
        consumers,
        charge.getWorld(),
        charge.getId());
    matrices.pop();
    super.render(charge, yaw, tickDelta, matrices, consumers, light);
  }

  @Override
  public Identifier getTexture(final BreachingChargeEntity charge) {
    return SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE;
  }
}
