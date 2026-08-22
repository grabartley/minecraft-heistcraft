package com.grahambartley.moredoors.registry;

import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.item.BaseDoorItem;
import net.minecraft.util.Identifier;

public record RegisteredDoor(DoorDefinition definition, BaseDoorBlock block, BaseDoorItem item) {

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
