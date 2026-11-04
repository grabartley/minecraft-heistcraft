package com.grahambartley.moredoors.client.render;

import com.grahambartley.moredoors.registry.RegisteredDoor;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.util.math.BlockPos;

public final class SwingHiddenModels implements ModelLoadingPlugin {

  private final List<RegisteredDoor> doors;
  private final Predicate<BlockPos> swinging;

  public SwingHiddenModels(final List<RegisteredDoor> doors, final Predicate<BlockPos> swinging) {
    this.doors = List.copyOf(doors);
    this.swinging = swinging;
  }

  public static void register(
      final List<RegisteredDoor> doors, final Predicate<BlockPos> swinging) {
    ModelLoadingPlugin.register(new SwingHiddenModels(doors, swinging));
  }

  @Override
  public void onInitializeModelLoader(final Context context) {
    context
        .modifyModelAfterBake()
        .register(
            ModelModifier.WRAP_LAST_PHASE,
            (model, modified) -> hideable(model, modified.topLevelId()));
  }

  BakedModel hideable(final BakedModel model, final ModelIdentifier topLevel) {
    return model != null && DoorWorldModels.placedDoor(topLevel, doors).isPresent()
        ? new SwingHiddenModel(model, swinging)
        : model;
  }
}
