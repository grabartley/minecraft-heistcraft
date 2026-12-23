package com.grahambartley.heistcraft.gametest.gunsmith;

import net.fabricmc.api.ModInitializer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class TestCutters implements ModInitializer {

  private static final Identifier ID = Identifier.of("heistcraft_gametest", "test_cutters");

  static final Item ITEM = new WearingItem(new Item.Settings().maxDamage(100));

  @Override
  public void onInitialize() {
    Registry.register(Registries.ITEM, ID, ITEM);
  }

  private static final class WearingItem extends Item {

    private WearingItem(final Settings settings) {
      super(settings);
    }

    @Override
    public ItemStack getRecipeRemainder(final ItemStack used) {
      final ItemStack worn = used.copy();
      worn.setDamage(used.getDamage() + 1);
      return worn;
    }
  }
}
