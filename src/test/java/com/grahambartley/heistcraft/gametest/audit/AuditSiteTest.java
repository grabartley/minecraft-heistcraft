package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AuditSiteTest {

  private static final AuditCell STAIR =
      new AuditCell(
          "minecraft:cobbled_deepslate_stairs", Map.of(), BlockShape.FULL, AuditCell.Trait.PLAIN);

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
  @DisplayName("a site remembers which exemptions it used")
  void usedExemptionsAreRemembered() {
    final AuditSite site =
        new Sketch()
            .site(
                List.of(
                    new Template.Exemption(AuditRule.OVERHANG, 1, 2, 3, "a shop sign"),
                    new Template.Exemption(AuditRule.ROOM, 4, 4, 4, "never fires")));
    assertTrue(site.excused().isEmpty());
    site.report(AuditRule.OVERHANG, 1, 2, 3, "note");
    assertEquals(Set.of("OVERHANG sketch 1,2,3"), site.excused());
  }

  @Test
  @DisplayName("a cell outside every piece is never reported")
  void cellsOutsidePiecesAreNotReported() {
    final Sketch sketch = new Sketch();
    sketch.grid().put(-1, 2, 3, STAIR);
    final AuditSite site = sketch.site();
    site.report(AuditRule.STAIR_RISE, -1, 2, 3, "note");
    assertTrue(site.faults().isEmpty());
  }

  @Test
  @DisplayName("of many cells the fault lands on one that does not change with rotation")
  void reportOneChoosesTheLowest() {
    final AuditSite site = new Sketch().site();
    site.reportOne(AuditRule.FLOATING, List.of(new int[] {5, 2, 5}, new int[] {7, 1, 7}), "note");
    assertEquals("FLOATING sketch 7,1,7", site.faults().getFirst().key());
  }

  @Test
  void aFaultIsOnlyListedOnce() {
    final AuditSite site = new Sketch().site();
    site.report(AuditRule.REACH, 1, 2, 3, "one");
    site.report(AuditRule.REACH, 1, 2, 3, "two");
    assertEquals(1, site.faults().size());
  }
}
