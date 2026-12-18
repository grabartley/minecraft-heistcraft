package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.grahambartley.heistcraft.config.GunConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GunOptionsTest {

  private static final HeistCraftConfig CUSTOM =
      HeistCraftConfig.DEFAULT.withGuns(new GunConfig(250, false, true));

  private static ConfigOption<HeistCraftConfig> option(final String id) {
    return GunOptions.section().option(id).orElseThrow();
  }

  @ParameterizedTest
  @CsvSource({
    "guns.gunDamage,250",
    "guns.explosivesBreakBlocks,false",
    "guns.explosivesBreakBlocksInWard,true"
  })
  @DisplayName("each option reads its own value out of the config")
  void readsItsOwnValue(final String id, final String value) {
    assertEquals(value, option(id).displayValue(CUSTOM));
  }

  @ParameterizedTest
  @CsvSource({
    "guns.gunDamage,100",
    "guns.explosivesBreakBlocks,true",
    "guns.explosivesBreakBlocksInWard,false"
  })
  @DisplayName("each option defaults to what the settings table says")
  void defaultsAsTheTableSays(final String id, final String value) {
    assertEquals(value, option(id).displayValue(HeistCraftConfig.DEFAULT));
  }

  @ParameterizedTest
  @CsvSource({
    "guns.gunDamage,40",
    "guns.explosivesBreakBlocks,true",
    "guns.explosivesBreakBlocksInWard,false"
  })
  @DisplayName("each option writes its own value")
  void writesItsOwnValue(final String id, final String value) {
    OptionWrites.assertWrites(option(id), CUSTOM, value);
  }

  @ParameterizedTest
  @CsvSource({"guns.gunDamage,9", "guns.gunDamage,501"})
  @DisplayName("a value outside the range is refused")
  void refusesOutOfRange(final String id, final String value) {
    assertInstanceOf(ConfigChange.Rejected.class, option(id).propose(CUSTOM, value));
  }

  @Test
  @DisplayName("the section is the guns section and holds its three options in order")
  void sectionIsGuns() {
    assertEquals("guns", GunOptions.section().id());
    assertEquals(
        List.of("guns.gunDamage", "guns.explosivesBreakBlocks", "guns.explosivesBreakBlocksInWard"),
        GunOptions.options().stream().map(ConfigOption::id).toList());
  }
}
