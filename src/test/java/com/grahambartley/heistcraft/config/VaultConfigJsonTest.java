package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class VaultConfigJsonTest {

  @Test
  @DisplayName("the defaults survive being written and read back")
  void defaultsRoundTrip() {
    assertEquals(
        VaultConfig.DEFAULT, VaultConfigJson.read(VaultConfigJson.write(VaultConfig.DEFAULT)));
  }

  @Test
  @DisplayName("changed settings survive being written and read back")
  void changesRoundTrip() {
    final VaultConfig changed =
        VaultConfig.DEFAULT
            .withVaultsEnabled(true)
            .withBankRarity(300)
            .withHeatGain(250)
            .withFailsafeLavaDestroysItems(false)
            .withDeedChance(40);
    assertEquals(changed, VaultConfigJson.read(VaultConfigJson.write(changed)));
  }

  @Test
  @DisplayName("an empty section reads as the defaults")
  void emptyReadsDefaults() {
    assertEquals(VaultConfig.DEFAULT, VaultConfigJson.read(new JsonObject()));
  }

  @Test
  @DisplayName("an out of range value is clamped on load")
  void clampsOnLoad() {
    final JsonObject section = new JsonObject();
    section.addProperty("vaultRarity", 9000);
    assertEquals(400, VaultConfigJson.read(section).vaultRarity());
  }
}
