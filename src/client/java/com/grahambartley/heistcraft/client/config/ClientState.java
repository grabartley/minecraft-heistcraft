package com.grahambartley.heistcraft.client.config;

public record ClientState(boolean configScreenHintShown, boolean sirenLights, boolean heatHud) {

  public static final boolean DEFAULT_CONFIG_SCREEN_HINT_SHOWN = false;

  public static final boolean DEFAULT_SIREN_LIGHTS = true;

  public static final boolean DEFAULT_HEAT_HUD = true;

  public static final ClientState DEFAULT =
      new ClientState(DEFAULT_CONFIG_SCREEN_HINT_SHOWN, DEFAULT_SIREN_LIGHTS, DEFAULT_HEAT_HUD);

  public ClientState withConfigScreenHintShown(final boolean shown) {
    return new ClientState(shown, sirenLights, heatHud);
  }

  public ClientState withSirenLights(final boolean on) {
    return new ClientState(configScreenHintShown, on, heatHud);
  }

  public ClientState withHeatHud(final boolean on) {
    return new ClientState(configScreenHintShown, sirenLights, on);
  }
}
