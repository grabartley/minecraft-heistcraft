package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.grahambartley.heistcraft.EnglishText;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultOptionsTest {

  private static ConfigOption<HeistCraftConfig> option(final String id) {
    return VaultOptions.section().option(id).orElseThrow();
  }

  @Test
  @DisplayName("there is one option for every setting the PRD lists")
  void allThere() {
    assertEquals(35, VaultOptions.options().size());
  }

  @ParameterizedTest
  @CsvSource({
    "vaults.vaultsEnabled,true",
    "vaults.vaultRarity,200",
    "vaults.heatResetMinutes,9",
    "vaults.failsafeLavaDestroysItems,false",
    "vaults.rearmDays,0",
    "vaults.deedChance,50"
  })
  @DisplayName("an option writes its own value and reads it back")
  @SuppressWarnings("unchecked")
  void writes(final String id, final String value) {
    final ConfigChange<HeistCraftConfig> change =
        option(id).propose(HeistCraftConfig.DEFAULT, value);
    assertEquals(
        value,
        option(id)
            .displayValue(
                ((ConfigChange.Accepted<HeistCraftConfig>)
                        assertInstanceOf(ConfigChange.Accepted.class, change))
                    .value()));
  }

  @ParameterizedTest
  @CsvSource({
    "vaults.vaultRarity,24",
    "vaults.vaultRarity,401",
    "vaults.failsafeWarningSeconds,4",
    "vaults.heatGain,9",
    "vaults.deedChance,101"
  })
  @DisplayName("a value outside the range is refused")
  void refusesOutOfRange(final String id, final String value) {
    assertInstanceOf(
        ConfigChange.Rejected.class, option(id).propose(HeistCraftConfig.DEFAULT, value));
  }

  @Test
  @DisplayName("heat bands set out of order are refused")
  void refusesDisorderedBands() {
    assertInstanceOf(
        ConfigChange.Rejected.class,
        option(VaultOptions.HEAT_STIRRING).propose(HeistCraftConfig.DEFAULT, "95"));
  }

  @Test
  @DisplayName("every option has a name and a description")
  void hasText() {
    for (final ConfigOption<HeistCraftConfig> item : VaultOptions.options()) {
      final String key = "heistcraft.config.option." + item.id();
      assertEquals(true, EnglishText.hasTextFor(key), key);
      assertEquals(true, EnglishText.hasTextFor(key + ".description"), key);
    }
  }
}
