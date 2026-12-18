package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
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

  private static AuditSite placedWithAirAt(
      final AuditGrid grid, final int x, final int y, final int z) {
    final Template template =
        new Template(
            "placed",
            16,
            16,
            16,
            List.of(new Template.Block(x, y, z, AuditCell.AIR.block(), Map.of(), null)),
            List.of());
    return new AuditSite(
            "placed",
            grid,
            List.of(new PlacedPiece(template, 0, 0, 0, 0)),
            List.of(),
            List.of(),
            List.of(),
            OptionalInt.of(0),
            false,
            Sketch.BOOK)
        .placedInWorld();
  }

  @Test
  @DisplayName("in the world, a block that grew where the template left air is not reported")
  void grownBlocksAreNotTheTemplates() {
    final Sketch sketch = new Sketch();
    sketch.grid().put(1, 2, 3, Sketch.cell("minecraft:spruce_leaves"));
    final AuditSite site = placedWithAirAt(sketch.grid(), 1, 2, 3);
    assertTrue(site.grewIn(1, 2, 3));
    site.report(AuditRule.OVERHANG, 1, 2, 3, "note");
    assertTrue(site.faults().isEmpty());
  }

  @Test
  @DisplayName("an air cell the template left empty is still reported")
  void emptyAirIsStillReported() {
    final AuditSite site = placedWithAirAt(new Sketch().grid(), 1, 2, 3);
    assertFalse(site.grewIn(1, 2, 3));
    site.report(AuditRule.ROOM, 1, 2, 3, "note");
    assertEquals(1, site.faults().size());
  }

  @Test
  @DisplayName("in the world, lava that flowed into the template's air is still reported")
  void fluidInTemplateAirIsReported() {
    final Sketch sketch = new Sketch();
    sketch.grid().put(1, 2, 3, Sketch.cell("minecraft:lava"));
    final AuditSite site = placedWithAirAt(sketch.grid(), 1, 2, 3);
    assertFalse(site.grewIn(1, 2, 3));
    site.report(AuditRule.OVERHANG, 1, 2, 3, "note");
    assertEquals(1, site.faults().size());
  }

  @Test
  @DisplayName("in the world, a fault on an open cell the template left unset is still reported")
  void openUnsetCellsAreReported() {
    final AuditSite site = placedWithAirAt(new Sketch().grid(), 9, 9, 9);
    site.report(AuditRule.DOOR_GAP, 1, 2, 3, "note");
    assertEquals(1, site.faults().size());
  }

  @Test
  @DisplayName(
      "in the world, a fault on natural rock the template left unset is not the template's")
  void naturalRockIsNotReported() {
    final Sketch sketch = new Sketch();
    sketch.grid().put(1, 2, 3, Sketch.cell("minecraft:stone"));
    final AuditSite site = placedWithAirAt(sketch.grid(), 9, 9, 9);
    site.report(AuditRule.OVERHANG, 1, 2, 3, "note");
    assertTrue(site.faults().isEmpty());
  }
}
