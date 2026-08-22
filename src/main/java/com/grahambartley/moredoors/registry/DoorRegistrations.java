package com.grahambartley.moredoors.registry;

import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.item.BaseDoorItem;
import net.minecraft.util.Identifier;

public interface DoorRegistrations {

  void registerBlock(Identifier id, BaseDoorBlock block);

  void registerItem(Identifier id, BaseDoorItem item);
}
