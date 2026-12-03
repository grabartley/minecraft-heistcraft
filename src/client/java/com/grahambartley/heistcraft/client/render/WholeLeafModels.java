package com.grahambartley.heistcraft.client.render;

import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.HeistCraft;
import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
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
      final DoorHinge hinge) {
    final LeafIndex index = loaded.get(style);
    if (index == null) {
      return Optional.empty();
    }
    return index
        .piece(leafWidth, height, column, row, hinge)
        .map(id -> MinecraftClient.getInstance().getBakedModelManager().getModel(id));
  }

  @Override
  public void onInitializeModelLoader(
      final Map<String, LeafIndex> indexes, final ModelLoadingPlugin.Context context) {
    loaded = Map.copyOf(indexes);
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
              indexes.put(style, read(style, resource));
            });
    return indexes;
  }

  private static LeafIndex read(final String style, final Resource resource) {
    try (Reader reader = resource.getReader()) {
      return LeafIndex.parse(style, JsonParser.parseReader(reader).getAsJsonObject());
    } catch (final IOException | JsonParseException | IllegalStateException e) {
      throw new IllegalStateException("The leaf index of " + style + " cannot be read", e);
    }
  }
}
