package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SupportRuleTest {

  @Test
  @DisplayName("what touches the ground passes")
  void connectedPasses() {
    final AuditSite site =
        new Sketch().ground(0).layer(0, "#####").layer(1, "#   #").layer(2, "#####").site();
    SupportRule.check(site);
    assertTrue(site.faults().isEmpty());
  }

  @Test
  @DisplayName("a block joined to nothing floats")
  void aLoneBlockFails() {
    final AuditSite site =
        new Sketch().ground(0).layer(0, "#####", "#####").layer(3, "     ", "  #  ").site();
    SupportRule.check(site);
    assertEquals(List.of(AuditRule.FLOATING), Sketch.rules(site));
  }

  @Test
  @DisplayName("stepped blocks that touch along an edge still stand")
  void anEdgeIsContact() {
    final AuditSite site =
        new Sketch().ground(0).layer(0, "#####").layer(1, "#####").layer(2, " #   ", "  #").site();
    SupportRule.check(site);
    assertTrue(site.faults().isEmpty(), () -> site.faults().toString());
  }

  @Test
  @DisplayName("a slab out from a wall by one cell is an overhang")
  void aShelfFails() {
    final AuditSite site =
        new Sketch()
            .ground(0)
            .layer(0, "#####", "#####", "#####")
            .layer(1, "#####")
            .layer(2, "#####", "  _  ")
            .layer(3, "#####")
            .site();
    SupportRule.check(site);
    assertEquals(List.of(AuditRule.OVERHANG), Sketch.rules(site));
  }
}
