package com.grahambartley.heistcraft.client.render.gear;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.vault.unique.UniqueItems;
import com.grahambartley.shared.guns.api.FittedMods;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

final class GildedGuns {

  private static final Identifier GILDED = Identifier.of(HeistCraft.MOD_ID, "gilded");

  private GildedGuns() {}

  static void register() {
    for (final Firearm gun : Firearm.values()) {
      ModelPredicateProviderRegistry.register(
          Gunsmithing.gun(gun), GILDED, (stack, world, holder, seed) -> isGilded(stack) ? 1 : 0);
    }
  }

  private static boolean isGilded(final ItemStack gun) {
    return FittedMods.list(gun).values().stream()
        .anyMatch(mod -> mod.isOf(UniqueItems.gildingKit()));
  }
}
