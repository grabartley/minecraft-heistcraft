package com.grahambartley.heistcraft.config;

import com.google.gson.JsonObject;
import java.util.function.BiFunction;
import java.util.function.Function;

public record ConfigJsonSection<T>(
    String key,
    Function<HeistCraftConfig, T> reader,
    BiFunction<HeistCraftConfig, T, HeistCraftConfig> writer,
    Function<T, JsonObject> toJson,
    Function<JsonObject, T> fromJson) {

  public void writeTo(final JsonObject root, final HeistCraftConfig config) {
    root.add(key, toJson.apply(reader.apply(config)));
  }

  public HeistCraftConfig readFrom(final JsonObject root, final HeistCraftConfig base) {
    return writer.apply(base, fromJson.apply(ConfigJson.readObject(root, key)));
  }
}
