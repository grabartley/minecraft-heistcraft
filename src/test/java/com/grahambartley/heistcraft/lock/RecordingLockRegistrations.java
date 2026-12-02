package com.grahambartley.heistcraft.lock;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;

final class RecordingLockRegistrations implements LockRegistrations {

  private final Map<Identifier, Item> items = new LinkedHashMap<>();

  @Override
  public void registerItem(final Identifier id, final Item item) {
    items.put(id, item);
  }

  Map<Identifier, Item> items() {
    return items;
  }
}
