package com.grahambartley.moredoors.client.render;

import com.grahambartley.moredoors.registry.RegisteredDoor;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public final class SwingHiddenModels implements ModelLoadingPlugin {

  private final Set<Identifier> swingingDoors;
  private final Predicate<BlockPos> swinging;

  public SwingHiddenModels(final List<RegisteredDoor> doors, final Predicate<BlockPos> swinging) {
    this.swingingDoors =
        doors.stream()
            .filter(door -> door.definition().kind().drawnInTheWorld())
            .map(door -> door.definition().id())
            .collect(Collectors.toUnmodifiableSet());
    this.swinging = swinging;
  }

  public static void register(
      final List<RegisteredDoor> doors, final Predicate<BlockPos> swinging) {
    ModelLoadingPlugin.register(new SwingHiddenModels(doors, swinging));
  }

  @Override
  public void onInitializeModelLoader(final Context context) {
    context.modifyModelAfterBake().register(this::hideable);
  }

  BakedModel hideable(final BakedModel model, final ModelModifier.AfterBake.Context context) {
    return model != null && DoorWorldModels.isPlacedModelOf(context.topLevelId(), swingingDoors)
        ? new SwingHiddenModel(model, swinging)
        : model;
  }
}
