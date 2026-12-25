package com.grahambartley.heistcraft.config;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.shared.config.api.ConfigFiles;
import com.grahambartley.shared.config.api.ConfigValues;
import com.grahambartley.shared.config.api.Setting;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigFixtures {

  public static final HeistCraftConfig LOCKS_OFF =
      with(
          LockConfig.LOCKS_ENABLED,
          false,
          LockConfig.LOCKPICKING_ENABLED,
          false,
          LockConfig.DROP_LOCK_ON_BREAK,
          false);

  public static final HeistCraftConfig SLIDING_OFF =
      with(
          SlidingDoorConfig.SLIDING_DOORS_ENABLED,
          false,
          AutomaticDoorConfig.ENABLED,
          false,
          AutomaticDoorConfig.DETECTION_DISTANCE,
          6);

  private ConfigFixtures() {}

  public static <T> HeistCraftConfig with(final Setting<T> setting, final T value) {
    return HeistCraftConfig.from(defaults().with(setting, value));
  }

  public static <T, U> HeistCraftConfig with(
      final Setting<T> first, final T firstValue, final Setting<U> second, final U secondValue) {
    return HeistCraftConfig.from(defaults().with(first, firstValue).with(second, secondValue));
  }

  public static <T, U, V> HeistCraftConfig with(
      final Setting<T> first,
      final T firstValue,
      final Setting<U> second,
      final U secondValue,
      final Setting<V> third,
      final V thirdValue) {
    return HeistCraftConfig.from(
        defaults().with(first, firstValue).with(second, secondValue).with(third, thirdValue));
  }

  public static HeistCraftConfig loaded(final Path world, final String section, final String json)
      throws IOException {
    final JsonObject root = new JsonObject();
    root.addProperty("schemaVersion", 1);
    root.add(section, JsonParser.parseString(json));
    final Path file = world.resolve(HeistCraftConfig.SPEC.worldFile());
    Files.createDirectories(file.getParent());
    Files.writeString(file, root.toString());
    return HeistCraftConfig.from(ConfigFiles.loadWorld(HeistCraftConfig.SPEC, world));
  }

  private static ConfigValues defaults() {
    return ConfigValues.defaults(HeistCraftConfig.SPEC);
  }
}
