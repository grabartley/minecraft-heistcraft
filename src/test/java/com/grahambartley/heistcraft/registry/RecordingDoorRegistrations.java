package com.grahambartley.heistcraft.registry;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.util.Identifier;

final class RecordingDoorRegistrations implements DoorRegistrations {

  private final Map<Identifier, Block> blocks = new LinkedHashMap<>();
  private final Map<Identifier, BlockItem> items = new LinkedHashMap<>();

  @Override
  public void registerBlock(final Identifier id, final Block block) {
    blocks.put(id, block);
  }

  @Override
  public void registerItem(final Identifier id, final BlockItem item) {
    items.put(id, item);
  }

  Map<Identifier, Block> blocks() {
    return blocks;
  }

  Map<Identifier, BlockItem> items() {
    return items;
  }
}
