package com.grahambartley.heistcraft.client.render.gear;

import com.grahambartley.heistcraft.client.render.thrown.ThrownPropRenderer;
import com.grahambartley.heistcraft.vault.bag.LootBags;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.component.type.DyedColorComponent;

public final class GearRenderers {

  private static final int MASK_LAYER = 0;
  private static final float LOOT_BAG_SIZE = 0.8f;
  private static final int UNTINTED = 0xFFFFFFFF;

  private GearRenderers() {}

  public static void register() {
    EntityRendererRegistry.register(HeistGear.noisemakerEntity(), ThrownPropRenderer::new);
    EntityRendererRegistry.register(HeistGear.thrownCaltropsEntity(), ThrownPropRenderer::new);
    EntityRendererRegistry.register(
        LootBags.entity(), context -> new ThrownPropRenderer<>(context, LOOT_BAG_SIZE));
    EntityRendererRegistry.register(HeistGear.caltropsEntity(), CaltropsRenderer::new);
    EntityRendererRegistry.register(
        HeistGear.breachingChargeEntity(), BreachingChargeRenderer::new);
    ColorProviderRegistry.ITEM.register(
        (stack, layer) ->
            layer == MASK_LAYER
                ? DyedColorComponent.getColor(stack, DyedColorComponent.DEFAULT_COLOR)
                : UNTINTED,
        HeistGear.heistMask());
  }
}
