package com.grahambartley.heistcraft.client.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ClientStateTest {

  @Test
  @DisplayName("a fresh installation has not yet been shown the config screen hint")
  void documentedDefaults() {
    assertFalse(ClientState.DEFAULT.configScreenHintShown());
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  @DisplayName("setting the hint flag produces a new state carrying that value")
  void withHintShownProducesUpdatedState(final boolean shown) {
    assertEquals(
        shown, ClientState.DEFAULT.withConfigScreenHintShown(shown).configScreenHintShown());
  }

  @Test
  @DisplayName("updating leaves the original state untouched, so it cannot be changed in place")
  void updatingDoesNotMutateTheOriginal() {
    final ClientState original = ClientState.DEFAULT;

    original.withConfigScreenHintShown(true);

    assertFalse(original.configScreenHintShown());
  }

  @Test
  @DisplayName("two states with the same value are equal, so saving compares cleanly")
  void statesWithTheSameValueAreEqual() {
    assertEquals(
        new ClientState(true, true, true), ClientState.DEFAULT.withConfigScreenHintShown(true));
    assertTrue(new ClientState(true, true, true).equals(new ClientState(true, true, true)));
  }

  @org.junit.jupiter.api.Test
  void heatHudIsOnByDefaultAndCanBeTurnedOff() {
    assertTrue(ClientState.DEFAULT.heatHud());
    assertEquals(new ClientState(false, true, false), ClientState.DEFAULT.withHeatHud(false));
  }

  @org.junit.jupiter.api.Test
  void sirenLightsAreOnByDefaultAndCanBeTurnedOff() {
    assertTrue(ClientState.DEFAULT.sirenLights());
    assertEquals(new ClientState(false, false, true), ClientState.DEFAULT.withSirenLights(false));
  }
}
