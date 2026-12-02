package com.grahambartley.heistcraft.client.registry;

import com.grahambartley.heistcraft.hatch.RegisteredHatch;
import com.grahambartley.heistcraft.registry.DoorTransparency;
import com.grahambartley.heistcraft.registry.RegisteredDoor;
import java.util.List;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.render.RenderLayer;

public final class DoorRenderLayers {

  private DoorRenderLayers() {}

  public static void register(final List<RegisteredDoor> doors) {
    doors.forEach(
        door ->
            BlockRenderLayerMap.INSTANCE.putBlock(
                door.block(), layerFor(door.definition().transparency())));
  }

  public static void registerHatches(final List<RegisteredHatch> hatches) {
    hatches.forEach(
        hatch ->
            BlockRenderLayerMap.INSTANCE.putBlock(
                hatch.block(), layerFor(hatch.definition().transparency())));
  }

  public static RenderLayer layerFor(final DoorTransparency transparency) {
    return switch (transparency) {
      case CUTOUT -> RenderLayer.getCutout();
      case TRANSLUCENT -> RenderLayer.getTranslucent();
    };
  }
}
