package com.grahambartley.heistcraft.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.Optional;

public final class ClientStateSerializer {

  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

  static final String KEY_CONFIG_SCREEN_HINT_SHOWN = "configScreenHintShown";
  static final String KEY_SIREN_LIGHTS = "sirenLights";
  static final String KEY_HEAT_HUD = "heatHud";

  private ClientStateSerializer() {}

  public static String toJson(final ClientState state) {
    final JsonObject root = new JsonObject();
    root.addProperty(KEY_CONFIG_SCREEN_HINT_SHOWN, state.configScreenHintShown());
    root.addProperty(KEY_SIREN_LIGHTS, state.sirenLights());
    root.addProperty(KEY_HEAT_HUD, state.heatHud());
    return GSON.toJson(root);
  }

  public static Optional<ClientState> fromJson(final String json) {
    final JsonObject root;
    try {
      root = GSON.fromJson(json, JsonObject.class);
    } catch (final JsonParseException ex) {
      return Optional.empty();
    }
    if (root == null) {
      return Optional.empty();
    }
    return Optional.of(
        new ClientState(
            readBoolean(
                root, KEY_CONFIG_SCREEN_HINT_SHOWN, ClientState.DEFAULT_CONFIG_SCREEN_HINT_SHOWN),
            readBoolean(root, KEY_SIREN_LIGHTS, ClientState.DEFAULT_SIREN_LIGHTS),
            readBoolean(root, KEY_HEAT_HUD, ClientState.DEFAULT_HEAT_HUD)));
  }

  private static boolean readBoolean(
      final JsonObject root, final String key, final boolean fallback) {
    final JsonElement element = root.get(key);
    if (element == null
        || !element.isJsonPrimitive()
        || !element.getAsJsonPrimitive().isBoolean()) {
      return fallback;
    }
    return element.getAsBoolean();
  }
}
