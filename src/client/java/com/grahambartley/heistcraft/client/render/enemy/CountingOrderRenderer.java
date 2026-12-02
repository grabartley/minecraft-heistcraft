package com.grahambartley.heistcraft.client.render.enemy;

import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public final class CountingOrderRenderer<T extends CountingOrderEntity>
    extends MobEntityRenderer<T, CountingOrderModel<T>> {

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
  protected float getLyingAngle(final T entity) {
    return getModel().authorsItsDeath() ? 0.0f : super.getLyingAngle(entity);
  }

  @Override
  public Identifier getTexture(final T entity) {
    return texture;
  }
}
