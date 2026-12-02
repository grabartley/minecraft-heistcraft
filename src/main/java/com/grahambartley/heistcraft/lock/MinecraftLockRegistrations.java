package com.grahambartley.heistcraft.lock;

import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class MinecraftLockRegistrations implements LockRegistrations {

  @Override
  public void registerItem(final Identifier id, final Item item) {
    Registry.register(Registries.ITEM, id, item);
  }
}
