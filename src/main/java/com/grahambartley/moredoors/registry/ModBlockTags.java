package com.grahambartley.moredoors.registry;

import com.grahambartley.moredoors.MoreDoors;
import net.minecraft.block.Block;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public final class ModBlockTags {

  public static final TagKey<Block> SILENT_DOORS =
      TagKey.of(RegistryKeys.BLOCK, Identifier.of(MoreDoors.MOD_ID, "silent_doors"));

  private ModBlockTags() {}
}
