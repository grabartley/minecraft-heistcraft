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
    final LeafIndex index = loaded.get(style);
    if (index == null) {
      return Optional.empty();
    }
    final Optional<Identifier> id = index.piece(leafWidth, height, column, row, hinge, dye);
    if (id.isEmpty()) {
      reportMissing(
          style, leafWidth + "x" + height + " cell " + column + "," + row + " " + hinge.asString());
    }
    return id.map(WholeLeafModels::baked);
  }

  public static Optional<BakedModel> flapPiece(
      final String style,
      final int leafWidth,
      final int height,
      final int column,
      final DoorHinge hinge,
      final DoorDye dye) {
    final LeafIndex index = loaded.get(style);
    if (index == null) {
      return Optional.empty();
    }
    final Optional<Identifier> id = index.flapPiece(leafWidth, height, column, hinge, dye);
    if (id.isEmpty()) {
      reportMissing(style, leafWidth + "x" + height + " flap " + column + " " + hinge.asString());
    }
    return id.map(WholeLeafModels::baked);
  }

  private static BakedModel baked(final Identifier id) {
    return MinecraftClient.getInstance().getBakedModelManager().getModel(id);
  }

  static boolean reportMissing(final String style, final String cell) {
    if (!MISSING.add(style)) {
      return false;
    }
    HeistCraft.LOGGER.warn(
        "The leaf index of {} has no piece for {}, so that cell and any others missing are not drawn",
        style,
        cell);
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
