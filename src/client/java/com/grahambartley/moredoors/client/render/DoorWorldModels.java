package com.grahambartley.moredoors.client.render;

import java.util.Set;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.util.Identifier;

public final class DoorWorldModels {

  public static final String INVENTORY_VARIANT = "inventory";

  private DoorWorldModels() {}

  public static boolean isPlacedModelOf(
      final ModelIdentifier topLevel, final Set<Identifier> doors) {
    return topLevel != null
        && !INVENTORY_VARIANT.equals(topLevel.getVariant())
        && doors.contains(topLevel.id());
  }
}
