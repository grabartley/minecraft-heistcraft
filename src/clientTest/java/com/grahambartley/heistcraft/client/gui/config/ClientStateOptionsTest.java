package com.grahambartley.heistcraft.client.gui.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import com.grahambartley.heistcraft.client.config.ClientState;
import com.grahambartley.heistcraft.config.option.BooleanOption;
import com.grahambartley.heistcraft.config.option.ConfigOption;
import com.grahambartley.heistcraft.config.option.OptionLabels;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ClientStateOptionsTest {

  private static BooleanOption<ClientState> settingsHint() {
    return assertInstanceOf(
        BooleanOption.class,
        ClientStateOptions.section().option(ClientStateOptions.SHOW_SETTINGS_HINT).orElseThrow());
  }

  private static BooleanOption<ClientState> sirenLights() {
    return assertInstanceOf(
        BooleanOption.class,
        ClientStateOptions.section().option(ClientStateOptions.SIREN_LIGHTS).orElseThrow());
  }

  private static BooleanOption<ClientState> heatHud() {
    return assertInstanceOf(
        BooleanOption.class,
        ClientStateOptions.section().option(ClientStateOptions.HEAT_HUD).orElseThrow());
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  @DisplayName("the heat panel option reads and writes its own setting")
  void heatHudRoundTrips(final boolean on) {
    final ClientState written = heatHud().write(ClientState.DEFAULT, on);
    assertEquals(on, written.heatHud());
    assertEquals(on, heatHud().read(written));
  }

  @Test
  @DisplayName("the client section holds every client state option")
  void holdsEveryClientStateOption() {
    assertEquals("client", ClientStateOptions.section().id());
    assertEquals(List.of(settingsHint(), sirenLights(), heatHud()), ClientStateOptions.options());
    assertEquals(ClientStateOptions.options(), ClientStateOptions.section().options());
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  @DisplayName("the settings hint shows as on exactly when it has not been shown yet")
  void readsTheHintAsStillToCome(final boolean shown) {
    assertEquals(
        !shown,
        settingsHint().read(new ClientState(shown, ClientState.DEFAULT_SIREN_LIGHTS, true)));
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  @DisplayName("turning the settings hint on re-arms it, and off marks it as shown")
  void writesTheHintAsStillToCome(final boolean show) {
    assertEquals(!show, settingsHint().write(ClientState.DEFAULT, show).configScreenHintShown());
  }

  @Test
  @DisplayName("every client option and the client section have English text")
  void everyClientOptionHasEnglishText() {
    for (final ConfigOption<ClientState> option : ClientStateOptions.options()) {
      assertTrue(EnglishText.hasTextFor(OptionLabels.optionKey(option)), option.id());
      assertTrue(EnglishText.hasTextFor(OptionLabels.optionDescriptionKey(option)), option.id());
    }
    assertTrue(EnglishText.hasTextFor(OptionLabels.sectionKey(ClientStateOptions.section())));
    assertTrue(
        EnglishText.hasTextFor(OptionLabels.sectionDescriptionKey(ClientStateOptions.section())));
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  @DisplayName("the siren lights option reads and writes the stored choice")
  void readsAndWritesTheSirenLights(final boolean on) {
    final ClientState written = sirenLights().write(ClientState.DEFAULT, on);
    assertEquals(on, written.sirenLights());
    assertEquals(on, sirenLights().read(written));
  }
}
