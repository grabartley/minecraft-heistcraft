package com.grahambartley.heistcraft.client.render.gear;

import com.grahambartley.heistcraft.vault.kit.gear.CaltropsEntity;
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
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.random.Random;

public class CaltropsRenderer extends EntityRenderer<CaltropsEntity> {

  private static final int ACROSS = 3;
  private static final float SPACING = 1.0f;
  private static final float SCATTER = 0.35f;
  private static final float SIZE = 0.55f;
  private static final float LIFT = 0.02f;

  private final ItemRenderer items;

  public CaltropsRenderer(final EntityRendererFactory.Context context) {
    super(context);
    items = context.getItemRenderer();
  }

  @Override
  public void render(
      final CaltropsEntity caltrops,
      final float yaw,
      final float tickDelta,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final int light) {
    final ItemStack stack = new ItemStack(HeistGear.caltrops());
    final Random scatter = Random.create(caltrops.getUuid().getLeastSignificantBits());
    final float half = (ACROSS - 1) / 2.0f;
    for (int x = 0; x < ACROSS; x++) {
      for (int z = 0; z < ACROSS; z++) {
        matrices.push();
        matrices.translate(
            (x - half) * SPACING + (scatter.nextFloat() - 0.5f) * SCATTER,
            LIFT,
            (z - half) * SPACING + (scatter.nextFloat() - 0.5f) * SCATTER);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(scatter.nextFloat() * 360.0f));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0f));
        matrices.scale(SIZE, SIZE, SIZE);
        items.renderItem(
            stack,
            ModelTransformationMode.FIXED,
            light,
            OverlayTexture.DEFAULT_UV,
            matrices,
            consumers,
            caltrops.getWorld(),
            caltrops.getId());
        matrices.pop();
      }
    }
    super.render(caltrops, yaw, tickDelta, matrices, consumers, light);
  }

  @Override
  public Identifier getTexture(final CaltropsEntity caltrops) {
    return SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE;
  }
}
