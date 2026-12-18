package com.grahambartley.heistcraft.client.render;

import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.dye.DoorDye;
import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.function.Function;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.PreparableModelLoadingPlugin;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

public final class WholeLeafModels implements PreparableModelLoadingPlugin<Map<String, LeafIndex>> {

  static final String FOLDER = "door_leaves";
  private static final String SUFFIX = ".json";
  private static volatile Map<String, LeafIndex> loaded = Map.of();
  private static final Set<String> MISSING = ConcurrentHashMap.newKeySet();

  private WholeLeafModels() {}

  public static void register() {
    PreparableModelLoadingPlugin.register(WholeLeafModels::load, new WholeLeafModels());
  }

  public static Optional<BakedModel> piece(
      final String style,
      final int leafWidth,
      final int height,
      final int column,
      final int row,
      final DoorHinge hinge,
      final DoorDye dye) {
    return baked(style, index -> index.piece(leafWidth, height, column, row, hinge, dye));
  }

  public static Optional<BakedModel> flapPiece(
      final String style,
      final int leafWidth,
      final int height,
      final int column,
      final DoorHinge hinge,
      final DoorDye dye) {
    return baked(style, index -> index.flapPiece(leafWidth, height, column, hinge, dye));
  }

  private static Optional<BakedModel> baked(
      final String style, final Function<LeafIndex, Optional<Identifier>> lookup) {
    final LeafIndex index = loaded.get(style);
    if (index == null) {
      return Optional.empty();
    }
    final Optional<Identifier> id = lookup.apply(index);
    if (id.isEmpty()) {
      reportMissing(style);
    }
    return id.map(found -> MinecraftClient.getInstance().getBakedModelManager().getModel(found));
  }

  static boolean reportMissing(final String style) {
    if (!MISSING.add(style)) {
      return false;
    }
    HeistCraft.LOGGER.warn(
        "The leaf index of {} has no piece for a cell, so that cell is not drawn", style);
    return true;
  }

  @Override
  public void onInitializeModelLoader(
      final Map<String, LeafIndex> indexes, final ModelLoadingPlugin.Context context) {
    loaded = Map.copyOf(indexes);
    MISSING.clear();
    indexes.values().forEach(index -> context.addModels(index.pieces()));
  }

  static String styleOf(final Identifier file) {
    final String path = file.getPath();
    return path.substring(FOLDER.length() + 1, path.length() - SUFFIX.length());
  }

  private static CompletableFuture<Map<String, LeafIndex>> load(
      final ResourceManager manager, final Executor executor) {
    return CompletableFuture.supplyAsync(() -> read(manager), executor);
  }

  private static Map<String, LeafIndex> read(final ResourceManager manager) {
    final Map<String, LeafIndex> indexes = new HashMap<>();
    manager
        .findResources(
            FOLDER,
            id -> id.getNamespace().equals(HeistCraft.MOD_ID) && id.getPath().endsWith(SUFFIX))
        .forEach(
            (file, resource) -> {
              final String style = styleOf(file);
              read(style, resource).ifPresent(index -> indexes.put(style, index));
            });
    return indexes;
  }

  private static Optional<LeafIndex> read(final String style, final Resource resource) {
    try (Reader reader = resource.getReader()) {
      return Optional.of(LeafIndex.parse(style, JsonParser.parseReader(reader).getAsJsonObject()));
    } catch (final IOException | RuntimeException e) {
      HeistCraft.LOGGER.error(
          "The leaf index of {} cannot be read, so its door is not drawn", style, e);
      return Optional.empty();
    }
  }
}
