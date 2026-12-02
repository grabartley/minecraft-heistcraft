package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EnclosureRuleTest {

  private static Sketch shell() {
    return new Sketch().use('S', Sketch.cell("heistcraft:reinforced_quartz")).ground(0);
  }

  @Test
  @DisplayName("shell with open sky beside it shows above ground")
  void bareShellFails() {
    final AuditSite site = shell().layer(0, "#####").layer(1, " S   ").site();
    EnclosureRule.check(site);
    assertEquals(List.of(AuditRule.ENCLOSURE), Sketch.rules(site));
  }

  @Test
  @DisplayName("shell wrapped by a building is hidden")
  void wrappedShellPasses() {
    final AuditSite site =
        shell()
            .layer(0, "#####", "#####", "#####")
            .layer(1, "#####", "#.S.#", "#####")
            .layer(2, "#####", "#####", "#####")
            .site();
    EnclosureRule.check(site);
    assertTrue(site.faults().isEmpty());
  }

  @Test
  @DisplayName("shell below the ground line is not judged")
  void buriedShellPasses() {
    final AuditSite site = shell().layer(-1, "SSSSS").layer(0, "#####").site();
    EnclosureRule.check(site);
    assertTrue(site.faults().isEmpty());
  }
}
