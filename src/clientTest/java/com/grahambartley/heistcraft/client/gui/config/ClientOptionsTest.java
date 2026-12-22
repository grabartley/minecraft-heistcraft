package com.grahambartley.heistcraft.client.gui.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import com.grahambartley.heistcraft.client.config.ClientSettings;
import com.grahambartley.heistcraft.config.option.BooleanOption;
import com.grahambartley.heistcraft.config.option.ChoiceOption;
import com.grahambartley.heistcraft.config.option.ConfigChange;
import com.grahambartley.heistcraft.config.option.ConfigOption;
import com.grahambartley.heistcraft.config.option.OptionLabels;
import com.grahambartley.shared.gore.client.api.GoreLevel;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

class ClientOptionsTest {

  private static BooleanOption<ClientSettings> settingsHint() {
    return assertInstanceOf(
        BooleanOption.class,
        ClientOptions.section().option(ClientOptions.SHOW_SETTINGS_HINT).orElseThrow());
  }

  private static BooleanOption<ClientSettings> sirenLights() {
    return assertInstanceOf(
        BooleanOption.class,
        ClientOptions.section().option(ClientOptions.SIREN_LIGHTS).orElseThrow());
  }

  private static BooleanOption<ClientSettings> heatHud() {
    return assertInstanceOf(
        BooleanOption.class, ClientOptions.section().option(ClientOptions.HEAT_HUD).orElseThrow());
  }

  private static ChoiceOption<ClientSettings> goreLevel() {
    return assertInstanceOf(
        ChoiceOption.class, ClientOptions.section().option(ClientOptions.GORE_LEVEL).orElseThrow());
  }

  @ParameterizedTest
  @EnumSource(GoreLevel.class)
  @DisplayName("the gore option offers every level under the gore module's own name for it")
  void goreLevelRoundTrips(final GoreLevel level) {
    assertTrue(goreLevel().choices().contains(level.id()));
    assertEquals(level.translationKey(), goreLevel().texts().choice(level.id()));
    assertTrue(EnglishText.hasTextFor(level.translationKey()));

    final ClientSettings chosen = ClientSettings.DEFAULT.withGoreLevel(level);
    assertEquals(
        ConfigChange.accepted(chosen), goreLevel().propose(ClientSettings.DEFAULT, level.id()));
    assertEquals(level.id(), goreLevel().read(chosen));
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  @DisplayName("the heat panel option reads and writes its own setting")
  void heatHudRoundTrips(final boolean on) {
    final ClientSettings written = heatHud().write(ClientSettings.DEFAULT, on);
    assertEquals(on, written.state().heatHud());
    assertEquals(on, heatHud().read(written));
  }

  @Test
  @DisplayName("the client section holds every client state option")
  void holdsEveryClientStateOption() {
    assertEquals("client", ClientOptions.section().id());
    assertEquals(
        List.of(settingsHint(), sirenLights(), heatHud(), goreLevel()), ClientOptions.options());
    assertEquals(ClientOptions.options(), ClientOptions.section().options());
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  @DisplayName("the settings hint shows as on exactly when it has not been shown yet")
  void readsTheHintAsStillToCome(final boolean shown) {
    assertEquals(
        !shown,
        settingsHint()
            .read(
                ClientSettings.DEFAULT.withState(state -> state.withConfigScreenHintShown(shown))));
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  @DisplayName("turning the settings hint on re-arms it, and off marks it as shown")
  void writesTheHintAsStillToCome(final boolean show) {
    assertEquals(
        !show, settingsHint().write(ClientSettings.DEFAULT, show).state().configScreenHintShown());
  }

  @Test
  @DisplayName("every client option and the client section have English text")
  void everyClientOptionHasEnglishText() {
    for (final ConfigOption<ClientSettings> option : ClientOptions.options()) {
      assertTrue(EnglishText.hasTextFor(OptionLabels.optionKey(option)), option.id());
      assertTrue(EnglishText.hasTextFor(OptionLabels.optionDescriptionKey(option)), option.id());
    }
    assertTrue(EnglishText.hasTextFor(OptionLabels.sectionKey(ClientOptions.section())));
    assertTrue(EnglishText.hasTextFor(OptionLabels.sectionDescriptionKey(ClientOptions.section())));
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  @DisplayName("the siren lights option reads and writes the stored choice")
  void readsAndWritesTheSirenLights(final boolean on) {
    final ClientSettings written = sirenLights().write(ClientSettings.DEFAULT, on);
    assertEquals(on, written.state().sirenLights());
    assertEquals(on, sirenLights().read(written));
  }
}
