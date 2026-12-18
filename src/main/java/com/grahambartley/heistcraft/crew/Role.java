package com.grahambartley.heistcraft.crew;

import com.grahambartley.heistcraft.HeistCraft;
import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.StringIdentifiable;

public enum Role implements StringIdentifiable {
  MASTERMIND("mastermind", carried("mastermind")),
  LOCKSMITH("locksmith", carried("locksmith_picks", "locksmith_ears")),
  LOOKOUT("lookout", carried("lookout")),
  ENGINEER("engineer", carried("engineer")),
  MUSCLE("muscle", new RoleKit.Worn(kitTag("muscle_armour"), 3)),
  WHEELMAN("wheelman", carried("wheelman"));

  public static final Codec<Role> CODEC = StringIdentifiable.createCodec(Role::values);

  private final String key;
  private final RoleKit kit;

  Role(final String key, final RoleKit kit) {
    this.key = key;
    this.kit = kit;
  }

  public RoleKit kit() {
    return kit;
  }

  @Override
  public String asString() {
    return key;
  }

  public static TagKey<Item> kitTag(final String name) {
    return TagKey.of(RegistryKeys.ITEM, Identifier.of(HeistCraft.MOD_ID, "role_kit/" + name));
  }

  private static RoleKit carried(final String... names) {
    return new RoleKit.Carried(List.of(names).stream().map(Role::kitTag).toList());
  }
}
