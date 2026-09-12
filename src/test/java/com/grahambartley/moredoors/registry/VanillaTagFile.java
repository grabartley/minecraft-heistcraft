package com.grahambartley.moredoors.registry;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public record VanillaTagFile(Path root, String kind, String name) {

  public static final Path DEFAULT_ROOT =
      DoorStyleResources.RESOURCE_ROOT.resolve("data/minecraft/tags");

  public static VanillaTagFile block(final String name) {
    return new VanillaTagFile(DEFAULT_ROOT, "block", name);
  }

  public static VanillaTagFile item(final String name) {
    return new VanillaTagFile(DEFAULT_ROOT, "item", name);
  }

  public Path path() {
    return root.resolve(kind).resolve(name + ".json");
  }

  public List<String> values() throws IOException {
    if (!Files.isRegularFile(path())) {
      return List.of();
    }
    final JsonObject parsed =
        new Gson().fromJson(Files.readString(path(), StandardCharsets.UTF_8), JsonObject.class);
    final List<String> values = new ArrayList<>();
    for (final JsonElement entry : parsed.getAsJsonArray("values")) {
      values.add(
          entry.isJsonObject()
              ? entry.getAsJsonObject().get("id").getAsString()
              : entry.getAsString());
    }
    return values;
  }

  public boolean contains(final String id) throws IOException {
    return values().contains(id);
  }
}
