package com.grahambartley.heistcraft.client.gui.config;

import com.grahambartley.heistcraft.client.config.ClientSettings;
import com.grahambartley.heistcraft.config.option.BooleanOption;
import com.grahambartley.heistcraft.config.option.ChoiceOption;
import com.grahambartley.heistcraft.config.option.ConfigOption;
import com.grahambartley.heistcraft.config.option.ConfigSection;
import com.grahambartley.heistcraft.config.option.OptionIds;
import com.grahambartley.heistcraft.config.option.OptionTexts;
import com.grahambartley.shared.gore.client.api.GoreLevel;
import java.util.Arrays;
import java.util.List;

public final class ClientOptions {

  public static final String SECTION = "client";
  public static final String SHOW_SETTINGS_HINT = OptionIds.of(SECTION, "showSettingsHint");
  public static final String SIREN_LIGHTS = OptionIds.of(SECTION, "sirenLights");
  public static final String HEAT_HUD = OptionIds.of(SECTION, "heatHud");
  public static final String GORE_LEVEL = OptionIds.of(SECTION, "goreLevel");

  private static final OptionTexts GORE_TEXTS =
      new OptionTexts(GoreLevel.OPTION_KEY, GoreLevel.TOOLTIP_KEY, GoreLevel.OPTION_KEY + ".");

  private static final List<ConfigOption<ClientSettings>> OPTIONS = buildOptions();
  private static final ConfigSection<ClientSettings> CLIENT_SECTION =
      new ConfigSection<>(SECTION, OPTIONS);

  private ClientOptions() {}

  public static ConfigSection<ClientSettings> section() {
    return CLIENT_SECTION;
  }

  public static List<ConfigOption<ClientSettings>> options() {
    return OPTIONS;
  }

  private static List<ConfigOption<ClientSettings>> buildOptions() {
    return List.of(
        new BooleanOption<>(
            SHOW_SETTINGS_HINT,
            settings -> !settings.state().configScreenHintShown(),
            (settings, show) ->
                settings.withState(state -> state.withConfigScreenHintShown(!show))),
        new BooleanOption<>(
            SIREN_LIGHTS,
            settings -> settings.state().sirenLights(),
            (settings, on) -> settings.withState(state -> state.withSirenLights(on))),
        new BooleanOption<>(
            HEAT_HUD,
            settings -> settings.state().heatHud(),
            (settings, on) -> settings.withState(state -> state.withHeatHud(on))),
        new ChoiceOption<>(
            GORE_LEVEL,
            GORE_TEXTS,
            Arrays.stream(GoreLevel.values()).map(GoreLevel::id).toList(),
            settings -> settings.goreLevel().id(),
            (settings, id) -> settings.withGoreLevel(GoreLevel.byId(id).orElseThrow())));
  }
}
