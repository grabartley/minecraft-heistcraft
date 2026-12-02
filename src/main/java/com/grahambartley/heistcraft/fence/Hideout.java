package com.grahambartley.heistcraft.fence;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.Locale;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.util.Identifier;

public enum Hideout {
  PLAINS,
  DESERT,
  SAVANNA,
  SNOWY,
  TAIGA;

  public Identifier template() {
    return Identifier.of(HeistCraft.MOD_ID, "village/" + biome() + "/hideout");
  }

  public RegistryKey<StructurePool> houses() {
    return RegistryKey.of(
        RegistryKeys.TEMPLATE_POOL, Identifier.ofVanilla("village/" + biome() + "/houses"));
  }

  private String biome() {
    return name().toLowerCase(Locale.ROOT);
  }
}
