package com.grahambartley.heistcraft.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class ConfigJson {

  private ConfigJson() {}

  public static JsonObject readObject(final JsonObject root, final String key) {
    if (root == null) {
      return null;
    }
    final JsonElement element = root.get(key);
    return element != null && element.isJsonObject() ? element.getAsJsonObject() : null;
  }

  public static int readInt(final JsonObject object, final String key, final int fallback) {
    return readNumber(object, key, fallback, JsonElement::getAsInt);
  }

  public static List<Integer> readInts(
      final JsonObject object, final String key, final List<Integer> fallback) {
    if (object == null || !(object.get(key) instanceof JsonArray array)) {
      return fallback;
    }
    final List<Integer> read = new ArrayList<>(fallback);
    for (int index = 0; index < Math.min(array.size(), read.size()); index++) {
      final int kept = fallback.get(index);
      read.set(index, asNumber(array.get(index), kept, JsonElement::getAsInt));
    }
    return List.copyOf(read);
  }

  public static JsonArray writeInts(final List<Integer> values) {
    final JsonArray array = new JsonArray();
    values.forEach(array::add);
    return array;
  }

  public static String readString(
      final JsonObject object, final String key, final String fallback) {
    final JsonElement element = primitive(object, key);
    if (element == null || !element.getAsJsonPrimitive().isString()) {
      return fallback;
    }
    return element.getAsString();
  }

  public static boolean readBoolean(
      final JsonObject object, final String key, final boolean fallback) {
    final JsonElement element = primitive(object, key);
    if (element == null || !element.getAsJsonPrimitive().isBoolean()) {
      return fallback;
    }
    return element.getAsBoolean();
  }

  private static <T> T readNumber(
      final JsonObject object,
      final String key,
      final T fallback,
      final Function<JsonElement, T> reader) {
    return asNumber(primitive(object, key), fallback, reader);
  }

  private static <T> T asNumber(
      final JsonElement element, final T fallback, final Function<JsonElement, T> reader) {
    if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
      return fallback;
    }
    try {
      return reader.apply(element);
    } catch (final NumberFormatException ex) {
      return fallback;
    }
  }

  private static JsonElement primitive(final JsonObject object, final String key) {
    if (object == null) {
      return null;
    }
    final JsonElement element = object.get(key);
    return element != null && element.isJsonPrimitive() ? element : null;
  }
}
