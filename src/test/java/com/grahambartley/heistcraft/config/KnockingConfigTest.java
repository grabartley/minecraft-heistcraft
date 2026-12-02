package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class KnockingConfigTest {

  @Test
  @DisplayName("the default carries the shipped knock and doorbell settings")
  void documentedDefaults() {
    assertSame(KnockConfig.DEFAULT, KnockingConfig.DEFAULT.knocks());
    assertSame(DoorbellConfig.DEFAULT, KnockingConfig.DEFAULT.doorbells());
  }

  @Test
  @DisplayName("a missing half falls back to its defaults, so an old payload cannot leave a gap")
  void missingHalvesFallBackToDefaults() {
    final KnockingConfig config = new KnockingConfig(null, null);

    assertSame(KnockConfig.DEFAULT, config.knocks());
    assertSame(DoorbellConfig.DEFAULT, config.doorbells());
  }

  @Test
  @DisplayName("changing knocks leaves doorbells alone")
  void changingKnocksLeavesDoorbellsAlone() {
    final DoorbellConfig doorbells = new DoorbellConfig(false, 10, 20, 30);
    final KnockingConfig original = new KnockingConfig(KnockConfig.DEFAULT, doorbells);

    final KnockingConfig updated = original.withKnocks(knocks -> knocks.withRadius(5));

    assertEquals(5, updated.knocks().radius());
    assertSame(doorbells, updated.doorbells());
  }

  @Test
  @DisplayName("changing doorbells leaves knocks alone")
  void changingDoorbellsLeavesKnocksAlone() {
    final KnockConfig knocks = new KnockConfig(false, 10, 20);
    final KnockingConfig original = new KnockingConfig(knocks, DoorbellConfig.DEFAULT);

    final KnockingConfig updated = original.withDoorbells(doorbells -> doorbells.withVolume(33));

    assertEquals(33, updated.doorbells().volume());
    assertSame(knocks, updated.knocks());
  }
}
