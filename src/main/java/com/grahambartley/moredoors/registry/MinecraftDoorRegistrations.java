package com.grahambartley.moredoors.registry;

import net.minecraft.block.DoorBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class MinecraftDoorRegistrations implements DoorRegistrations {

  @Override
  public void registerBlock(final Identifier id, final DoorBlock block) {
    Registry.register(Registries.BLOCK, id, block);
  }

  @Override
  public void registerItem(final Identifier id, final BlockItem item) {
    Registry.register(Registries.ITEM, id, item);
  }
}
