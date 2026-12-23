package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.config.HeistConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HeistOptionsTest {

  private static final HeistCraftConfig CHANGED =
      HeistCraftConfig.DEFAULT.withHeists(new HeistConfig(6, 250, 300, false, 120, false, 30));

  private static ConfigOption<HeistCraftConfig> option(final String id) {
    return HeistOptions.section().option(id).orElseThrow();
  }

  @Test
  @DisplayName("each option reads its own field")
  void readsItsField() {
    assertEquals("6", option(HeistOptions.CREW_MAX_SIZE).displayValue(CHANGED));
    assertEquals("250", option(HeistOptions.SUSPICION_GAIN).displayValue(CHANGED));
    assertEquals("300", option(HeistOptions.NOTICE_SPEED).displayValue(CHANGED));
    assertEquals("false", option(HeistOptions.AWARENESS_INDICATORS).displayValue(CHANGED));
    assertEquals("120", option(HeistOptions.MARK_SECONDS).displayValue(CHANGED));
    assertEquals("false", option(HeistOptions.INTERIOR_REROLL_ENABLED).displayValue(CHANGED));
    assertEquals("30", option(HeistOptions.PLAN_BONUS).displayValue(CHANGED));
  }

  @Test
  @DisplayName("each option defaults as the table says")
  void defaultsAsTheTableSays() {
    assertEquals("15", option(HeistOptions.PLAN_BONUS).displayValue(HeistCraftConfig.DEFAULT));
    assertEquals("4", option(HeistOptions.CREW_MAX_SIZE).displayValue(HeistCraftConfig.DEFAULT));
    assertEquals("100", option(HeistOptions.SUSPICION_GAIN).displayValue(HeistCraftConfig.DEFAULT));
    assertEquals("100", option(HeistOptions.NOTICE_SPEED).displayValue(HeistCraftConfig.DEFAULT));
    assertEquals(
        "true", option(HeistOptions.AWARENESS_INDICATORS).displayValue(HeistCraftConfig.DEFAULT));
    assertEquals("60", option(HeistOptions.MARK_SECONDS).displayValue(HeistCraftConfig.DEFAULT));
    assertEquals(
        "true",
        option(HeistOptions.INTERIOR_REROLL_ENABLED).displayValue(HeistCraftConfig.DEFAULT));
  }

  @Test
  @DisplayName("the section is the heists section and holds only what is built")
  void sectionIsHeists() {
    assertEquals("heists", HeistOptions.section().id());
    assertTrue(HeistOptions.options().contains(option(HeistOptions.CREW_MAX_SIZE)));
    assertTrue(HeistOptions.options().contains(option(HeistOptions.SUSPICION_GAIN)));
    assertTrue(HeistOptions.options().contains(option(HeistOptions.NOTICE_SPEED)));
    assertTrue(HeistOptions.options().contains(option(HeistOptions.AWARENESS_INDICATORS)));
    assertTrue(HeistOptions.options().contains(option(HeistOptions.MARK_SECONDS)));
    assertTrue(HeistOptions.options().contains(option(HeistOptions.INTERIOR_REROLL_ENABLED)));
    assertTrue(HeistOptions.options().contains(option(HeistOptions.PLAN_BONUS)));
    assertEquals(7, HeistOptions.options().size());
  }
}
