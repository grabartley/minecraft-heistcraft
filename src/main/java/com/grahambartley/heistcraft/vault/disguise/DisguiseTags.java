package com.grahambartley.heistcraft.vault.disguise;

import com.grahambartley.heistcraft.HeistCraft;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public final class DisguiseTags {

  public static final TagKey<Item> DISGUISES = item("disguises");
  public static final TagKey<Item> DRAWS_SUSPICION = item("draws_suspicion");
  public static final TagKey<Item> CONCEALS_GUN = item("conceals_gun");
  public static final TagKey<Item> LOOT_BAGS = item("loot_bags");

  private DisguiseTags() {}

  private static TagKey<Item> item(final String name) {
    return TagKey.of(RegistryKeys.ITEM, Identifier.of(HeistCraft.MOD_ID, name));
  }
}
