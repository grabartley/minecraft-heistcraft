package com.grahambartley.heistcraft.client.registry;

import com.grahambartley.heistcraft.dye.DoorDye;
import com.grahambartley.heistcraft.item.DyedDoorItem;
import com.grahambartley.heistcraft.registry.RegisteredDoor;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.util.DyeColor;

public final class DyedDoorTints {

  public static final int GLASS_LAYER = 1;
  public static final int UNTINTED = 0xFFFFFFFF;

  private DyedDoorTints() {}

  public static void register(final List<RegisteredDoor> doors) {
    doors.stream()
        .filter(door -> door.item() instanceof DyedDoorItem)
        .forEach(
            door ->
                ColorProviderRegistry.ITEM.register(
                    (stack, layer) -> tint(layer, stack.get(DataComponentTypes.BASE_COLOR)),
                    door.item()));
  }

  public static int blockTint(final DoorDye dye) {
    return dye.color().map(DyeColor::getEntityColor).orElse(UNTINTED);
  }

  public static int tint(final int layer, final DyeColor color) {
    if (layer != GLASS_LAYER || color == null) {
      return UNTINTED;
    }
    return color.getEntityColor();
  }
}
