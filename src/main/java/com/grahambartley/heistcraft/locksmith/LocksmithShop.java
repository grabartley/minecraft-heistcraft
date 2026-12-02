package com.grahambartley.heistcraft.locksmith;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.Locale;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.util.Identifier;

public enum LocksmithShop {
  PLAINS(true),
  DESERT(false),
  SAVANNA(false),
  SNOWY(false),
  TAIGA(true);

  private final boolean mossy;

  LocksmithShop(final boolean mossy) {
    this.mossy = mossy;
  }

  public boolean mossy() {
    return mossy;
  }

  public Identifier template() {
    return Identifier.of(HeistCraft.MOD_ID, "village/" + biome() + "/locksmith_shop");
  }

  public RegistryKey<StructurePool> houses() {
    return RegistryKey.of(
        RegistryKeys.TEMPLATE_POOL, Identifier.ofVanilla("village/" + biome() + "/houses"));
  }

  private String biome() {
    return name().toLowerCase(Locale.ROOT);
  }
}
