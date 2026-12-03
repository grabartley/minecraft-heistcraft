package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StructureAuditTest {

  private static final Path DATA = Path.of("src/main/resources/data/heistcraft");
  private static final String BANK_HALL = "vault/bank/plains/hall_a";

  private static TemplateLibrary library;
  private static List<AuditFault> faults;

  @BeforeAll
  static void audit() throws IOException {
    library = TemplateFiles.library(DATA);
    faults = StructureAudit.run(library, new ShapeBook());
  }

  @Test
  @DisplayName("no shipped template has a fault")
  void shippedTemplatesHaveNoFaults() {
    assertEquals(List.of(), faults.stream().map(AuditFault::line).toList());
  }

  @Test
  @DisplayName("the Bank front steps rise one block per run, ending flush with the porch")
  void bankFrontStepsPass() {
    final Template hall = library.template(BANK_HALL).orElseThrow();
    assertEquals("minecraft:quartz_stairs", blockAt(hall, 17, 0, 30));
    assertEquals("minecraft:quartz_stairs", blockAt(hall, 17, 1, 29));
    assertEquals("minecraft:quartz_stairs", blockAt(hall, 17, 2, 28));
  }

  private static String blockAt(final Template template, final int x, final int y, final int z) {
    return template.blocks().stream()
        .filter(block -> block.x() == x && block.y() == y && block.z() == z)
        .map(Template.Block::name)
        .findFirst()
        .orElse(null);
  }

  @Test
  @DisplayName("the closet shutter is closed in by a wall on every side")
  void bankClosetShutterPasses() {
    final Template hall = library.template(BANK_HALL).orElseThrow();
    assertEquals("minecraft:quartz_bricks", blockAt(hall, 27, 3, 19));
    assertEquals("minecraft:quartz_bricks", blockAt(hall, 28, 3, 18));
    assertEquals("minecraft:quartz_bricks", blockAt(hall, 29, 3, 18));
  }

  @Test
  @DisplayName("the Bank front door is one pair of leaves with no cell between or over them")
  void bankDoorHasNoGaps() {
    final Template hall = library.template(BANK_HALL).orElseThrow();
    assertEquals("minecraft:dark_oak_door", blockAt(hall, 17, 3, 23));
    assertEquals("minecraft:dark_oak_door", blockAt(hall, 18, 3, 23));
  }

  @Test
  @DisplayName("the service stair, half a block per step in the raw cells, is walked")
  void aGoodRouteIsWalked() {
    final Template hall = library.template(BANK_HALL).orElseThrow();
    assertEquals("minecraft:stone_brick_stairs", blockAt(hall, 22, 2, 5));
    assertEquals("minecraft:stone_brick_stairs", blockAt(hall, 23, 1, 5));
    assertEquals("minecraft:stone_brick_stairs", blockAt(hall, 24, 0, 5));
    final StructureDef plains =
        library.structures().stream()
            .filter(structure -> structure.name().equals("bank_plains"))
            .findFirst()
            .orElseThrow();
    final AuditSite site =
        new LayoutSites(new ShapeBook())
            .site(new JigsawAssembler(library).assemble(plains, hall, 0));
    final WalkMap map = new Walker(site.openScene(), Body.PLAYER, Stride.STEPS_ONLY).from(21, 3, 5);
    assertTrue(map.reachesNear(22, 3, 5, 0, 0, 0));
    assertTrue(map.reachesNear(23, 2, 5, 0, 0, 0));
    assertTrue(map.reachesNear(24, 1, 5, 0, 0, 0));
  }

  @Test
  @DisplayName("walking a turned layout finds the same faults as walking it straight")
  void aTurnedLayoutWalksTheSame() {
    final Template hall = library.template("vault/waystation/cellar_a").orElseThrow();
    final StructureDef single = new StructureDef("single", "none", 0, OptionalInt.of(7), false);
    final List<String> straight = walkedAt(hall, single, 0);
    for (int turns = 1; turns < 4; turns++) {
      assertEquals(straight, walkedAt(hall, single, turns));
    }
  }

  private static List<String> walkedAt(
      final Template template, final StructureDef structure, final int turns) {
    final Layout layout =
        new Layout(
            "turned", structure, List.of(new PlacedPiece(template, turns, 0, 0, 0)), List.of());
    final AuditSite site = new LayoutSites(new ShapeBook()).site(layout);
    StructureAudit.walkRules(site);
    return site.faults().stream().map(AuditFault::key).sorted().toList();
  }

  @Test
  @DisplayName("an unknown template path is reported, not skipped")
  void anUnplacedTemplateIsAFault() {
    final Template lost = new Template("vault/lost", 1, 1, 1, List.of(), List.of());
    final TemplateLibrary small =
        new TemplateLibrary(Map.of("vault/lost", lost), Map.of(), List.of());
    assertEquals(
        List.of("ASSEMBLY vault/lost 0,0,0"),
        StructureAudit.run(small, new ShapeBook()).stream().map(AuditFault::key).toList());
  }

  @ParameterizedTest
  @CsvSource({"ROOM vault/lost 1:2:3,0", "ROOM vault/lost 1:2:4,1", "REACH vault/lost 1:2:3,1"})
  @DisplayName("an exemption no fault ever used is a fault of its own")
  void aStaleExemptionIsAFault(final String used, final int expected) {
    final Template lost =
        new Template(
            "vault/lost",
            1,
            1,
            1,
            List.of(),
            List.of(new Template.Exemption(AuditRule.ROOM, 1, 2, 3, "a void")));
    final TemplateLibrary small =
        new TemplateLibrary(Map.of("vault/lost", lost), Map.of(), List.of());
    final List<AuditFault> stale = StructureAudit.stale(small, Set.of(used.replace(':', ',')));
    assertEquals(expected, stale.size());
    stale.forEach(
        fault -> {
          assertEquals("STALE_EXEMPTION vault/lost 1,2,3", fault.key());
          assertEquals("ROOM never fires here: a void", fault.note());
        });
  }

  @Test
  @DisplayName("two stale exemptions at one position are both reported")
  void staleExemptionsAtOnePositionAreAllReported() {
    final Template lost =
        new Template(
            "vault/lost",
            1,
            1,
            1,
            List.of(),
            List.of(
                new Template.Exemption(AuditRule.ROOM, 0, 0, 0, "a void"),
                new Template.Exemption(AuditRule.REACH, 0, 0, 0, "a lamp")));
    final TemplateLibrary small =
        new TemplateLibrary(Map.of("vault/lost", lost), Map.of(), List.of());
    assertEquals(
        2,
        StructureAudit.run(small, new ShapeBook()).stream()
            .filter(fault -> fault.rule() == AuditRule.STALE_EXEMPTION)
            .count());
  }
}
