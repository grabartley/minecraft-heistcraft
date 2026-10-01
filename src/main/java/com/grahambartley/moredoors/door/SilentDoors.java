package com.grahambartley.moredoors.door;

import com.grahambartley.moredoors.MoreDoors;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public final class SilentDoors {

  public static final TagKey<Block> TAG =
      TagKey.of(RegistryKeys.BLOCK, Identifier.of(MoreDoors.MOD_ID, "silent_doors"));

  private SilentDoors() {}

  public static boolean isSilent(final BlockState state) {
    return state.isIn(TAG);
  }
}
