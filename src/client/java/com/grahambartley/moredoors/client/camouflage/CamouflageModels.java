package com.grahambartley.moredoors.client.camouflage;

import com.grahambartley.moredoors.MoreDoorsClient;
import com.grahambartley.moredoors.block.CamouflageDoorBlock;
import com.grahambartley.moredoors.client.render.DoorWorldModels;
import com.grahambartley.moredoors.registry.RegisteredDoor;
import java.util.List;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.minecraft.client.render.model.BakedModel;

public final class CamouflageModels implements ModelLoadingPlugin {

  private final List<RegisteredDoor> doors;

  public CamouflageModels(final List<RegisteredDoor> doors) {
    this.doors =
        doors.stream().filter(door -> door.block() instanceof CamouflageDoorBlock).toList();
  }

  public static void register(final List<RegisteredDoor> doors) {
    ModelLoadingPlugin.register(new CamouflageModels(doors));
  }

  @Override
  public void onInitializeModelLoader(final Context context) {
    context.modifyModelAfterBake().register(this::wrapped);
  }

  private BakedModel wrapped(
      final BakedModel model, final ModelModifier.AfterBake.Context context) {
    if (model == null || DoorWorldModels.placedDoor(context.topLevelId(), doors).isEmpty()) {
      return model;
    }
    return new CamouflageBakedModel(model, MoreDoorsClient.camouflage());
  }
}
