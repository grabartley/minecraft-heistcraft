package com.grahambartley.heistcraft.gunsmith;

import com.grahambartley.heistcraft.HeistCraft;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public enum RoundKind {
  PISTOL("pistol_rounds"),
  RIFLE("rifle_rounds"),
  SHELL("shotgun_shells"),
  DART("sleep_darts"),
  JAMMER_DART("jammer_darts"),
  NET("nets"),
  HARPOON("harpoons"),
  PAINT("paint_pellets"),
  FLARE("flares"),
  GAS("gas_grenades");

  private final TagKey<Item> tag;

  RoundKind(final String tagName) {
    this.tag = TagKey.of(RegistryKeys.ITEM, Identifier.of(HeistCraft.MOD_ID, tagName));
  }

  public TagKey<Item> tag() {
    return tag;
  }
}
