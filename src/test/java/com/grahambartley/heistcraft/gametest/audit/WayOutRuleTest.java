package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class WayOutRuleTest {

  private static Sketch hall() {
    return new Sketch()
        .layer(0, "###########", "###########", "###########")
        .layer(1, "###########", "...........", "###########")
        .layer(2, "###########", "...........", "###########")
        .layer(3, "###########", "###########", "###########")
        .fixture(VaultFixture.DEPOSIT_BOX, 9, 1, 0)
        .way(0, 1, 1);
  }

  @Test
  @DisplayName("an open way from a box to outside passes")
  void anOpenWayPasses() {
    final AuditSite site = hall().site();
    WayOutRule.check(site);
    assertTrue(site.faults().isEmpty());
  }

  @Test
  @DisplayName("a cage across the only way out is a fault")
  void aCageAcrossTheOnlyWayFails() {
    final AuditSite site =
        hall().fixture(VaultFixture.CAGE, 5, 1, 1).fixture(VaultFixture.CAGE, 5, 2, 1).site();
    WayOutRule.check(site);
    assertEquals(List.of(AuditRule.WAY_OUT), Sketch.rules(site));
  }

  @Test
  @DisplayName("a cage kept clear by a way out marker never drops")
  void aKeptClearCageStaysUp() {
    final AuditSite site =
        hall()
            .fixture(VaultFixture.CAGE, 5, 1, 1)
            .fixture(VaultFixture.CAGE, 5, 2, 1)
            .fixture(VaultFixture.WAY_OUT, 6, 1, 1)
            .site();
    WayOutRule.check(site);
    assertTrue(site.faults().isEmpty());
  }

  @ParameterizedTest
  @EnumSource(
      value = VaultFixture.class,
      names = {"DEPOSIT_BOX", "LOCKER"})
  @DisplayName("a box in a shut room does not count a spot on the far side of its wall")
  void aBoxDoesNotReachThroughAWall(final VaultFixture box) {
    final AuditSite site =
        new Sketch()
            .layer(0, "#########", "#########", "#########", "#########", "#########", "#########")
            .layer(1, "#########", ".........", "#########", "#...#...#", "#.......#", "#########")
            .layer(2, "#########", ".........", "#########", "#.......#", "#.......#", "#########")
            .layer(3, "#########", "#########", "#########", "#########", "#########", "#########")
            .fixture(box, 4, 1, 3)
            .way(0, 1, 1)
            .site();
    WayOutRule.check(site);
    assertEquals(List.of(AuditRule.WAY_OUT), Sketch.rules(site));
  }

  @Test
  @DisplayName("a box reached across a waist high counter still finds its way out")
  void aBoxReachedAcrossACounterPasses() {
    final AuditSite site =
        new Sketch()
            .layer(0, "#########", "#########", "#########", "#########")
            .layer(1, "#########", ".........", "#########", "#########")
            .layer(2, "#########", ".........", ".........", "#########")
            .layer(3, "#########", "#########", "#########", "#########")
            .fixture(VaultFixture.DEPOSIT_BOX, 4, 1, 3)
            .way(0, 1, 1)
            .site();
    WayOutRule.check(site);
    assertTrue(site.faults().isEmpty());
  }
}
