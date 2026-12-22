package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.config.GoreConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class GoreOptionsTest {

  private static ConfigOption<HeistCraftConfig> option(final String id) {
    return GoreOptions.section().option(id).orElseThrow();
  }

  @ParameterizedTest
  @CsvSource({
    "gore.dismembermentEnabled,false,true",
    "gore.dismembermentEnabled,true,false",
    "gore.playersCanBeMaimed,true,false",
    "gore.playersCanBeMaimed,false,true"
  })
  @DisplayName("each option reads its own value out of the config")
  void readsItsOwnValue(final String id, final boolean dismemberment, final boolean players) {
    final HeistCraftConfig config =
        HeistCraftConfig.DEFAULT.withGore(new GoreConfig(dismemberment, players));
    final boolean own = id.equals(GoreOptions.DISMEMBERMENT_ENABLED) ? dismemberment : players;
    assertEquals(Boolean.toString(own), option(id).displayValue(config));
  }

  @ParameterizedTest
  @ValueSource(strings = {"gore.dismembermentEnabled", "gore.playersCanBeMaimed"})
  @DisplayName("each option is on by default")
  void onByDefault(final String id) {
    assertEquals("true", option(id).displayValue(HeistCraftConfig.DEFAULT));
  }

  @ParameterizedTest
  @ValueSource(strings = {"gore.dismembermentEnabled", "gore.playersCanBeMaimed"})
  @DisplayName("each option writes its own value")
  void writesItsOwnValue(final String id) {
    OptionWrites.assertWrites(option(id), HeistCraftConfig.DEFAULT, "false");
  }

  @Test
  @DisplayName("the section is the gore section and holds its two options in order")
  void sectionIsGore() {
    assertEquals("gore", GoreOptions.section().id());
    assertEquals(
        List.of("gore.dismembermentEnabled", "gore.playersCanBeMaimed"),
        GoreOptions.options().stream().map(ConfigOption::id).toList());
  }
}
