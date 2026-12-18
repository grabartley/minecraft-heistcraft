package com.grahambartley.heistcraft.vault.kit.gear;

import com.grahambartley.heistcraft.HeistCraft;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public final class GearTags {

  public static final TagKey<Block> WEAK_WALLS = block("weak_walls");
  public static final TagKey<Block> CROWBAR_SLOW = block("crowbar_pries/sewer_grates");
  public static final TagKey<Block> CROWBAR_QUICK = block("crowbar_pries/supply_crates");
  public static final TagKey<Item> CHEST_RIG_HOLDS = item("chest_rig_holds");
  public static final TagKey<Item> LOOT_BAGS = item("loot_bags");
  public static final TagKey<EntityType<?>> SADDLEBAG_MOUNTS =
      TagKey.of(RegistryKeys.ENTITY_TYPE, id("saddlebag_mounts"));

  private GearTags() {}

  private static TagKey<Block> block(final String name) {
    return TagKey.of(RegistryKeys.BLOCK, id(name));
  }

  private static TagKey<Item> item(final String name) {
    return TagKey.of(RegistryKeys.ITEM, id(name));
  }

  private static Identifier id(final String name) {
    return Identifier.of(HeistCraft.MOD_ID, name);
  }
}
