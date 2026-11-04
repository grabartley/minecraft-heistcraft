package com.grahambartley.moredoors.client.render;

import com.grahambartley.moredoors.registry.RegisteredDoor;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.util.ModelIdentifier;

public final class DoorWorldModels {

  private static final String INVENTORY_VARIANT = "inventory";

  private DoorWorldModels() {}

  public static Optional<RegisteredDoor> placedDoor(
      final ModelIdentifier topLevel, final List<RegisteredDoor> doors) {
    if (topLevel == null || INVENTORY_VARIANT.equals(topLevel.getVariant())) {
      return Optional.empty();
    }
    return doors.stream().filter(door -> door.definition().id().equals(topLevel.id())).findFirst();
  }
}
