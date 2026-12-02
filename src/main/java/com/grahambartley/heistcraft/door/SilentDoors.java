package com.grahambartley.heistcraft.door;

import com.grahambartley.heistcraft.HeistCraft;
import net.minecraft.block.Block;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public final class SilentDoors {

  public static final TagKey<Block> TAG =
      TagKey.of(RegistryKeys.BLOCK, Identifier.of(HeistCraft.MOD_ID, "silent_doors"));

  private SilentDoors() {}

  public static boolean isSilent(final Block block) {
    return block.getRegistryEntry().isIn(TAG);
  }
}
