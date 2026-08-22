package com.grahambartley.moredoors.registry;

import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.item.BaseDoorItem;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.util.Identifier;

final class RecordingDoorRegistrations implements DoorRegistrations {

  private final Map<Identifier, BaseDoorBlock> blocks = new LinkedHashMap<>();
  private final Map<Identifier, BaseDoorItem> items = new LinkedHashMap<>();

  @Override
  public void registerBlock(final Identifier id, final BaseDoorBlock block) {
    blocks.put(id, block);
  }

  @Override
  public void registerItem(final Identifier id, final BaseDoorItem item) {
    items.put(id, item);
  }

  Map<Identifier, BaseDoorBlock> blocks() {
    return blocks;
  }

  Map<Identifier, BaseDoorItem> items() {
    return items;
  }
}
