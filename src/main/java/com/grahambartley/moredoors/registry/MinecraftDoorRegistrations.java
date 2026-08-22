package com.grahambartley.moredoors.registry;

import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.item.BaseDoorItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class MinecraftDoorRegistrations implements DoorRegistrations {

  @Override
  public void registerBlock(final Identifier id, final BaseDoorBlock block) {
    Registry.register(Registries.BLOCK, id, block);
  }

  @Override
  public void registerItem(final Identifier id, final BaseDoorItem item) {
    Registry.register(Registries.ITEM, id, item);
  }
}
