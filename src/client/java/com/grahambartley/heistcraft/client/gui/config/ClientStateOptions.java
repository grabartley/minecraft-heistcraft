package com.grahambartley.heistcraft.client.gui.config;

import com.grahambartley.heistcraft.client.config.ClientState;
import com.grahambartley.heistcraft.config.option.BooleanOption;
import com.grahambartley.heistcraft.config.option.ConfigOption;
import com.grahambartley.heistcraft.config.option.ConfigSection;
import com.grahambartley.heistcraft.config.option.OptionIds;
import java.util.List;

public final class ClientStateOptions {

  public static final String SECTION = "client";
  public static final String SHOW_SETTINGS_HINT = OptionIds.of(SECTION, "showSettingsHint");
  public static final String SIREN_LIGHTS = OptionIds.of(SECTION, "sirenLights");
  public static final String HEAT_HUD = OptionIds.of(SECTION, "heatHud");

  private static final List<ConfigOption<ClientState>> OPTIONS = buildOptions();
  private static final ConfigSection<ClientState> CLIENT_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private ClientStateOptions() {}

  public static ConfigSection<ClientState> section() {
    return CLIENT_SECTION;
  }

  public static List<ConfigOption<ClientState>> options() {
    return OPTIONS;
  }

  private static List<ConfigOption<ClientState>> buildOptions() {
    return List.of(
        new BooleanOption<>(
            SHOW_SETTINGS_HINT,
            state -> !state.configScreenHintShown(),
            (state, show) -> state.withConfigScreenHintShown(!show)),
        new BooleanOption<>(SIREN_LIGHTS, ClientState::sirenLights, ClientState::withSirenLights),
        new BooleanOption<>(HEAT_HUD, ClientState::heatHud, ClientState::withHeatHud));
  }
}
