package com.grahambartley.heistcraft.client.render;

import com.grahambartley.heistcraft.block.DyedDoorBlock;
import com.grahambartley.heistcraft.dye.DoorDye;
import com.grahambartley.heistcraft.registry.RegisteredDoor;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.json.ModelVariant;
import net.minecraft.client.render.model.json.WeightedUnbakedModel;
import net.minecraft.client.util.ModelIdentifier;

public final class DyedDoorModels implements ModelLoadingPlugin {

  private final List<RegisteredDoor> dyedDoors;

  public DyedDoorModels(final List<RegisteredDoor> doors) {
    this.dyedDoors = doors.stream().filter(door -> door.block() instanceof DyedDoorBlock).toList();
  }

  public static void register(final List<RegisteredDoor> doors) {
    ModelLoadingPlugin.register(new DyedDoorModels(doors));
  }

  @Override
  public void onInitializeModelLoader(final Context context) {
    dyedDoors.forEach(door -> context.addModels(DyedDoorModelIds.allFor(door.name())));
    context.modifyModelAfterBake().register(this::recolourable);
  }

  private BakedModel recolourable(
      final BakedModel model, final ModelModifier.AfterBake.Context context) {
    final ModelIdentifier topLevel = context.topLevelId();
    if (model == null
        || topLevel == null
        || !(context.sourceModel() instanceof WeightedUnbakedModel weighted)
        || weighted.getVariants().size() != 1) {
      return model;
    }
    return styleOf(topLevel)
        .map(style -> bakeEveryDye(model, style, weighted.getVariants().get(0), context))
        .orElse(model);
  }

  private Optional<String> styleOf(final ModelIdentifier topLevel) {
    return dyedDoors.stream()
        .filter(door -> door.definition().id().equals(topLevel.id()))
        .map(RegisteredDoor::name)
        .findFirst();
  }

  private static BakedModel bakeEveryDye(
      final BakedModel undyed,
      final String style,
      final ModelVariant variant,
      final ModelModifier.AfterBake.Context context) {
    final Map<DoorDye, BakedModel> byDye = new EnumMap<>(DoorDye.class);
    byDye.put(DoorDye.UNDYED, undyed);
    for (final DoorDye dye : DoorDye.values()) {
      if (dye == DoorDye.UNDYED) {
        continue;
      }
      DyedDoorModelIds.recoloured(variant.getLocation(), style, dye)
          .map(id -> context.baker().bake(id, variant))
          .ifPresent(baked -> byDye.put(dye, baked));
    }
    return new DyedDoorBakedModel(byDye);
  }
}
