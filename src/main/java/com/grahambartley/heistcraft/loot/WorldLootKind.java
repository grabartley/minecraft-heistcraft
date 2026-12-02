package com.grahambartley.heistcraft.loot;

import com.grahambartley.heistcraft.config.LootConfig;
import com.mojang.serialization.Codec;
import net.minecraft.util.StringIdentifiable;

public enum WorldLootKind implements StringIdentifiable {
  LOCK("lock"),
  PICK("pick");

  public static final Codec<WorldLootKind> CODEC =
      StringIdentifiable.createCodec(WorldLootKind::values);

  private final String name;

  WorldLootKind(final String name) {
    this.name = name;
  }

  public boolean isEnabledIn(final LootConfig loot) {
    return this == LOCK ? loot.lockLootEnabled() : loot.pickLootEnabled();
  }

  @Override
  public String asString() {
    return name;
  }
}
