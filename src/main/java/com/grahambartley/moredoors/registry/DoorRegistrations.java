package com.grahambartley.moredoors.registry;

import net.minecraft.block.DoorBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.util.Identifier;

public interface DoorRegistrations {

  void registerBlock(Identifier id, DoorBlock block);

  void registerItem(Identifier id, BlockItem item);
}
