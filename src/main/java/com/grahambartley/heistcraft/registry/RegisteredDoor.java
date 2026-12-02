package com.grahambartley.heistcraft.registry;

import net.minecraft.block.DoorBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.util.Identifier;

public record RegisteredDoor(DoorDefinition definition, DoorBlock block, BlockItem item) {

  public RegisteredDoor {
    if (definition == null || block == null || item == null) {
      throw new IllegalArgumentException("A registered door needs a definition, block, and item");
    }
  }

  public Identifier id() {
    return definition.id();
  }

  public String name() {
    return definition.name();
  }
}
