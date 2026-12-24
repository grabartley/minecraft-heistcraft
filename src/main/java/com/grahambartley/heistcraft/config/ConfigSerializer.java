package com.grahambartley.heistcraft.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.List;
import java.util.Optional;

public final class ConfigSerializer {

  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

  private static final List<ConfigJsonSection<?>> SECTIONS =
      List.of(
          ConfigJsonSections.MULTI_BLOCK,
          ConfigJsonSections.SLIDING_DOORS,
          ConfigJsonSections.LOCKS,
          ConfigJsonSections.KNOCKING,
          ConfigJsonSections.ADVANCEMENTS,
          ConfigJsonSections.LOOT,
          ConfigJsonSections.CAMOUFLAGE,
          ConfigJsonSections.HATCHES,
          ConfigJsonSections.BUILT_IN_LOCKS,
          ConfigJsonSections.GATE_LEVERS,
          ConfigJsonSections.FENCE,
          ConfigJsonSections.SWITCHES,
          ConfigJsonSections.ALARMS,
          ConfigJsonSections.LOCKSMITH,
          ConfigJsonSections.VAULTS,
          ConfigJsonSections.HEISTS,
          ConfigJsonSections.GUNS,
          ConfigJsonSections.WANTED,
          ConfigJsonSections.GORE,
          ConfigJsonSections.JOBS,
          ConfigJsonSections.SKILLS);

  private ConfigSerializer() {}

  public static String toJson(final HeistCraftConfig config) {
    final JsonObject root = new JsonObject();
    for (final ConfigJsonSection<?> section : SECTIONS) {
      section.writeTo(root, config);
    }
    return GSON.toJson(root);
  }

  public static Optional<HeistCraftConfig> fromJson(final String json) {
    final JsonObject root;
    try {
      root = GSON.fromJson(json, JsonObject.class);
    } catch (final JsonParseException ex) {
      return Optional.empty();
    }
    if (root == null) {
      return Optional.empty();
    }
    HeistCraftConfig config = HeistCraftConfig.DEFAULT;
    for (final ConfigJsonSection<?> section : SECTIONS) {
      config = section.readFrom(root, config);
    }
    return Optional.of(config);
  }
}
