package com.grahambartley.moredoors.config;

import com.google.gson.JsonObject;
import java.util.function.BiFunction;
import java.util.function.Function;

public record ConfigJsonSection<T>(
    String key,
    Function<MoreDoorsConfig, T> reader,
    BiFunction<MoreDoorsConfig, T, MoreDoorsConfig> writer,
    Function<T, JsonObject> toJson,
    Function<JsonObject, T> fromJson) {

  public void writeTo(final JsonObject root, final MoreDoorsConfig config) {
    root.add(key, toJson.apply(reader.apply(config)));
  }

  public MoreDoorsConfig readFrom(final JsonObject root, final MoreDoorsConfig base) {
    return writer.apply(base, fromJson.apply(ConfigJson.readObject(root, key)));
  }
}
