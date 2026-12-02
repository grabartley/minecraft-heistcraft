package com.grahambartley.heistcraft.lock;

import net.minecraft.item.Item;
import net.minecraft.util.Identifier;

public interface LockRegistrations {

  void registerItem(Identifier id, Item item);
}
