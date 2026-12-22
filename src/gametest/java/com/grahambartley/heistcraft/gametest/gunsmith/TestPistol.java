package com.grahambartley.heistcraft.gametest.gunsmith;

import com.grahambartley.shared.guns.api.GunItem;
import net.fabricmc.api.ModInitializer;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class TestPistol implements ModInitializer {

  private static final Identifier ID = Identifier.of("heistcraft_gametest", "test_pistol");

  static final Item ITEM = new GunItem(ID, new Item.Settings().maxDamage(100));

  @Override
  public void onInitialize() {
    Registry.register(Registries.ITEM, ID, ITEM);
  }
}
