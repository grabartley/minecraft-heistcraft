package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.config.HeistConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HeistOptionsTest {

  private static ConfigOption<HeistCraftConfig> crewMaxSize() {
    return HeistOptions.section().option(HeistOptions.CREW_MAX_SIZE).orElseThrow();
  }

  @Test
  @DisplayName("the crew size reads its own field")
  void readsItsField() {
    assertEquals(
        "6", crewMaxSize().displayValue(HeistCraftConfig.DEFAULT.withHeists(new HeistConfig(6))));
  }

  @Test
  @DisplayName("the crew size defaults as the table says")
  void defaultsAsTheTableSays() {
    assertEquals("4", crewMaxSize().displayValue(HeistCraftConfig.DEFAULT));
  }

  @Test
  @DisplayName("the section is the heists section and holds only what is built")
  void sectionIsHeists() {
    assertEquals("heists", HeistOptions.section().id());
    assertTrue(HeistOptions.options().contains(crewMaxSize()));
    assertEquals(1, HeistOptions.options().size());
  }
}
