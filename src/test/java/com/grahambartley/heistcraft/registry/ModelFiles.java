package com.grahambartley.heistcraft.registry;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.util.Identifier;

public final class ModelFiles {

  private static final Path ASSETS = DoorStyleResources.RESOURCE_ROOT.resolve("assets");

  private ModelFiles() {}

  public static JsonObject modelAt(final Path file) throws IOException {
    return new Gson().fromJson(Files.readString(file), JsonObject.class);
  }

  public static Stream<JsonElement> elementsOf(final JsonObject model) {
    final JsonArray elements = model.getAsJsonArray("elements");
    return elements == null ? Stream.empty() : elements.asList().stream();
  }

  public static List<JsonObject> cubesDrawnBy(final String model) throws IOException {
    final Identifier id = Identifier.of(model);
    final Path file =
        ASSETS.resolve(id.getNamespace()).resolve("models").resolve(id.getPath() + ".json");
    if (!Files.exists(file)) {
      return List.of();
    }
    final JsonObject json = modelAt(file);
    if (!json.has("elements") && json.has("parent")) {
      return cubesDrawnBy(json.get("parent").getAsString());
    }
    return elementsOf(json).map(JsonElement::getAsJsonObject).toList();
  }
}
