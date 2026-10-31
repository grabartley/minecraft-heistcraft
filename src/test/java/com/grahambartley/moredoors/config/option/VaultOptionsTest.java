package com.grahambartley.moredoors.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.grahambartley.moredoors.EnglishText;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultOptionsTest {

  private static ConfigOption<MoreDoorsConfig> option(final String id) {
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
    final ConfigChange<MoreDoorsConfig> change = option(id).propose(MoreDoorsConfig.DEFAULT, value);
    assertEquals(
        value,
        option(id)
            .displayValue(
                ((ConfigChange.Accepted<MoreDoorsConfig>)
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
        ConfigChange.Rejected.class, option(id).propose(MoreDoorsConfig.DEFAULT, value));
  }

  @Test
  @DisplayName("heat bands set out of order are refused")
  void refusesDisorderedBands() {
    assertInstanceOf(
        ConfigChange.Rejected.class,
        option(VaultOptions.HEAT_STIRRING).propose(MoreDoorsConfig.DEFAULT, "95"));
  }

  @Test
  @DisplayName("every option has a name and a description")
  void hasText() {
    for (final ConfigOption<MoreDoorsConfig> item : VaultOptions.options()) {
      final String key = "more-doors.config.option." + item.id();
      assertEquals(true, EnglishText.hasTextFor(key), key);
      assertEquals(true, EnglishText.hasTextFor(key + ".description"), key);
    }
  }
}
