package com.grahambartley.heistcraft.client.render.enemy;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.entity.EntityType;
import net.minecraft.util.Identifier;

public final class CountingOrderRenderers {

  private static final float ILLAGER_SHADOW = 0.5f;
  private static final float BAILIFF_SHADOW = 0.8f;
  private static final float AUDITOR_SHADOW = 1.2f;

  private CountingOrderRenderers() {}

  public static void register() {
    add(
        "turnkey",
        VaultEnemies.TURNKEY,
        TurnkeyModel::new,
        ILLAGER_SHADOW,
        TurnkeyModel::getTexturedModelData);
    add(
        "bellringer",
        VaultEnemies.BELLRINGER,
        BellringerModel::new,
        ILLAGER_SHADOW,
        BellringerModel::getTexturedModelData);
    add(
        "clerk",
        VaultEnemies.CLERK,
        ClerkModel::new,
        ILLAGER_SHADOW,
        ClerkModel::getTexturedModelData);
    add(
        "bailiff",
        VaultEnemies.BAILIFF,
        BailiffModel::new,
        BAILIFF_SHADOW,
        BailiffModel::getTexturedModelData);
    add(
        "auditor",
        VaultEnemies.AUDITOR,
        AuditorModel::new,
        AUDITOR_SHADOW,
        AuditorModel::getTexturedModelData);
  }

  private static <T extends CountingOrderEntity> void add(
      final String name,
      final EntityType<T> type,
      final Function<ModelPart, CountingOrderModel<T>> model,
      final float shadow,
      final EntityModelLayerRegistry.TexturedModelDataProvider data) {
    final Identifier id = Identifier.of(HeistCraft.MOD_ID, name);
    final EntityModelLayer layer = new EntityModelLayer(id, "main");
    final Identifier texture =
        Identifier.of(HeistCraft.MOD_ID, "textures/entity/counting_order/" + name + ".png");
    EntityModelLayerRegistry.registerModelLayer(layer, data);
    EntityRendererRegistry.register(
        type,
        context ->
            new CountingOrderRenderer<>(
                context, model.apply(context.getPart(layer)), shadow, texture));
  }
}
