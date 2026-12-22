package com.grahambartley.heistcraft.client.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.shared.gore.client.api.GoreLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ClientSettingsTest {

  @Test
  @DisplayName("the defaults are the default client state with full gore")
  void defaults() {
    assertEquals(new ClientSettings(ClientState.DEFAULT, GoreLevel.FULL), ClientSettings.DEFAULT);
  }

  @Test
  @DisplayName("changing one half keeps the other")
  void changesKeepTheOtherHalf() {
    final ClientSettings changed =
        ClientSettings.DEFAULT
            .withGoreLevel(GoreLevel.OFF)
            .withState(state -> state.withHeatHud(false));

    assertEquals(
        new ClientSettings(ClientState.DEFAULT.withHeatHud(false), GoreLevel.OFF), changed);
  }
}
