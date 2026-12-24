package com.grahambartley.heistcraft.vault.pocket;

import com.grahambartley.heistcraft.HeistCraft;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public final class PocketTags {

  public static final TagKey<Item> USED_ON_GUARDS =
      TagKey.of(RegistryKeys.ITEM, Identifier.of(HeistCraft.MOD_ID, "used_on_guards"));

  private PocketTags() {}
}
