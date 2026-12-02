package com.grahambartley.heistcraft.registry;

import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.util.Identifier;

public interface DoorRegistrations {

  void registerBlock(Identifier id, Block block);

  void registerItem(Identifier id, BlockItem item);
}
