package com.grahambartley.heistcraft.compat;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.util.DyeColor;

public final class TestDyes {

  private TestDyes() {}

  public static Function<DyeColor, DyeItem> unbound() {
    final Map<DyeColor, DyeItem> dyes = new EnumMap<>(DyeColor.class);
    for (final DyeColor color : DyeColor.values()) {
      dyes.put(color, new DyeItem(color, new Item.Settings()));
    }
    return dyes::get;
  }
}
