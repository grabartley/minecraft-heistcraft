package com.grahambartley.moredoors.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class KnockingConfigTest {

  @Test
  @DisplayName("knocking and doorbells are both on by default")
  void documentedDefaults() {
    assertTrue(KnockingConfig.DEFAULT.knockingEnabled());
    assertTrue(KnockingConfig.DEFAULT.doorbellsEnabled());
  }

  @ParameterizedTest
  @CsvSource({"true,true", "true,false", "false,true", "false,false"})
  @DisplayName("doorbells are configured independently of knocking")
  void settingsAreIndependent(final boolean knocking, final boolean doorbells) {
    final KnockingConfig config = new KnockingConfig(knocking, doorbells);

    assertEquals(knocking, config.knockingEnabled());
    assertEquals(doorbells, config.doorbellsEnabled());
  }
}
