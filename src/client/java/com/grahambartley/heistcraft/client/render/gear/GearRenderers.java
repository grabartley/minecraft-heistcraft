package com.grahambartley.heistcraft.client.render.gear;

import com.grahambartley.heistcraft.client.render.thrown.ThrownPropRenderer;
import com.grahambartley.heistcraft.vault.bag.LootBags;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import com.grahambartley.heistcraft.vault.unique.UniqueItems;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.component.type.DyedColorComponent;

public final class GearRenderers {

  private static final int MASK_LAYER = 0;
  private static final float LOOT_BAG_SIZE = 0.8f;
  private static final int UNTINTED = 0xFFFFFFFF;
  private static final int CAP_GREEN = 0xFF2F6B4A;
  private static final int COAT_NAVY = 0xFF2C3E6B;
  private static final int WAISTCOAT_WINE = 0xFF7A2438;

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
    ClothLook.register(UniqueItems.tollKeepersCap(), CAP_GREEN);
    ClothLook.register(UniqueItems.harbourMastersCoat(), COAT_NAVY);
    ClothLook.register(UniqueItems.bankersWaistcoat(), WAISTCOAT_WINE);
    GildedGuns.register();
  }
}
