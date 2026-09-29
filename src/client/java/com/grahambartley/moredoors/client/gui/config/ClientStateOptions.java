package com.grahambartley.moredoors.client.gui.config;

import com.grahambartley.moredoors.client.config.ClientState;
import com.grahambartley.moredoors.config.option.BooleanOption;
import com.grahambartley.moredoors.config.option.ConfigOption;
import com.grahambartley.moredoors.config.option.ConfigSection;
import com.grahambartley.moredoors.config.option.OptionIds;
import java.util.List;

public final class ClientStateOptions {

  public static final String SECTION = "client";
  public static final String SHOW_SETTINGS_HINT = OptionIds.of(SECTION, "showSettingsHint");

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
            (state, show) -> state.withConfigScreenHintShown(!show)));
  }
}
