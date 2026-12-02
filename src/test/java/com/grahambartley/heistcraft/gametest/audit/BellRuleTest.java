package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.site.VaultFixture;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BellRuleTest {

  private static final String ROCK = "#########";

  private static Sketch hall() {
    return new Sketch()
        .layer(0, ROCK, ROCK, ROCK)
        .layer(1, ROCK, "....#....", ROCK)
        .layer(2, ROCK, "....#....", ROCK)
        .way(0, 1, 1)
        .fixture(VaultFixture.BELL, 2, 8, 1);
  }

  @Test
  @DisplayName("a bell with no pull is a fault")
  void noPullFails() {
    final AuditSite site = hall().site();
    BellRule.check(site);
    assertEquals(List.of(AuditRule.BELL_PULL), Sketch.rules(site));
  }

  @Test
  @DisplayName("a bell whose nearest pull can be walked to passes")
  void aReachablePullPasses() {
    final AuditSite site = hall().fixture(VaultFixture.BELL_PULL, 2, 2, 0).site();
    BellRule.check(site);
    assertTrue(site.faults().isEmpty());
  }

  @Test
  @DisplayName("a pull nobody can walk to does not count for its bell")
  void anUnreachablePullFails() {
    final AuditSite site = hall().fixture(VaultFixture.BELL_PULL, 7, 2, 0).site();
    BellRule.check(site);
    assertEquals(List.of(AuditRule.BELL_PULL_REACH, AuditRule.BELL_PULL), Sketch.rules(site));
  }
}
