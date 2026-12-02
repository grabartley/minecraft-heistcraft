package com.grahambartley.heistcraft.client.camouflage;

import com.grahambartley.heistcraft.block.CamouflageDoorBlock;
import com.grahambartley.heistcraft.registry.RegisteredDoor;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.color.block.BlockColorProvider;

public final class CamouflageTints {

  public static final int UNTINTED = -1;

  private CamouflageTints() {}

  public static void register(final List<RegisteredDoor> doors, final ClientCamouflage looks) {
    final BlockColorProvider tint =
        (state, world, pos, tintIndex) -> {
          if (world == null || pos == null) {
            return UNTINTED;
          }
          return looks
              .at(pos)
              .map(
                  cell ->
                      MinecraftClient.getInstance()
                          .getBlockColors()
                          .getColor(cell.look(), world, pos, tintIndex))
              .orElse(UNTINTED);
        };
    doors.stream()
        .filter(door -> door.block() instanceof CamouflageDoorBlock)
        .forEach(door -> ColorProviderRegistry.BLOCK.register(tint, door.block()));
  }
}
