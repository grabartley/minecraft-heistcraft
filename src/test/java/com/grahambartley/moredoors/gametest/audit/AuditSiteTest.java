package com.grahambartley.moredoors.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AuditSiteTest {

  @Test
  @DisplayName("a fault names the template, its local position and the rule")
  void aFaultIsLocated() {
    final AuditSite site = new Sketch().site();
    site.report(AuditRule.REACH, 1, 2, 3, "note");
    assertEquals("REACH sketch 1,2,3", site.faults().getFirst().key());
  }

  @Test
  @DisplayName("a tag with a reason excuses one rule at one position")
  void anExemptionExcuses() {
    final AuditSite site =
        new Sketch()
            .site(List.of(new Template.Exemption(AuditRule.OVERHANG, 1, 2, 3, "a shop sign")));
    site.report(AuditRule.OVERHANG, 1, 2, 3, "note");
    assertTrue(site.faults().isEmpty());
    site.report(AuditRule.REACH, 1, 2, 3, "note");
    site.report(AuditRule.OVERHANG, 1, 2, 4, "note");
    assertEquals(2, site.faults().size());
  }

  @Test
  void aFaultIsOnlyListedOnce() {
    final AuditSite site = new Sketch().site();
    site.report(AuditRule.REACH, 1, 2, 3, "one");
    site.report(AuditRule.REACH, 1, 2, 3, "two");
    assertEquals(1, site.faults().size());
  }
}
