package com.grahambartley.moredoors.registry;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.block.DoorBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.util.Identifier;

final class RecordingDoorRegistrations implements DoorRegistrations {

  private final Map<Identifier, DoorBlock> blocks = new LinkedHashMap<>();
  private final Map<Identifier, BlockItem> items = new LinkedHashMap<>();

  @Override
  public void registerBlock(final Identifier id, final DoorBlock block) {
    blocks.put(id, block);
  }

  @Override
  public void registerItem(final Identifier id, final BlockItem item) {
    items.put(id, item);
  }

  Map<Identifier, DoorBlock> blocks() {
    return blocks;
  }

  Map<Identifier, BlockItem> items() {
    return items;
  }
}
