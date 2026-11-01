package com.grahambartley.moredoors.client.config;

public record ClientState(boolean configScreenHintShown, boolean sirenLights) {

  public static final boolean DEFAULT_CONFIG_SCREEN_HINT_SHOWN = false;

  public static final boolean DEFAULT_SIREN_LIGHTS = true;

  public static final ClientState DEFAULT =
      new ClientState(DEFAULT_CONFIG_SCREEN_HINT_SHOWN, DEFAULT_SIREN_LIGHTS);

  public ClientState withConfigScreenHintShown(final boolean shown) {
    return new ClientState(shown, sirenLights);
  }

  public ClientState withSirenLights(final boolean on) {
    return new ClientState(configScreenHintShown, on);
  }
}
