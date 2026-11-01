package com.grahambartley.moredoors.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class StructureAuditTest {

  private static final Path DATA = Path.of("src/main/resources/data/more-doors");
  private static final Path KNOWN =
      Path.of("src/main/resources/structure_audit/known_template_faults.txt");
  private static final Path REPORT = Path.of("build/reports/structure-audit/template-faults.txt");
  private static final String BANK_HALL = "vault/bank/plains/hall_a";

  private static TemplateLibrary library;
  private static List<AuditFault> faults;
  private static Set<String> keys;

  @BeforeAll
  static void audit() throws IOException {
    library = TemplateFiles.library(DATA);
    faults = StructureAudit.run(library, new ShapeBook());
    keys = faults.stream().map(AuditFault::key).collect(Collectors.toSet());
    Files.createDirectories(REPORT.getParent());
    Files.write(REPORT, faults.stream().map(AuditFault::line).toList());
  }

  @Test
  @DisplayName(
      "every shipped template fault is on the known list, and every listed one still fires")
  void shippedTemplatesMatchTheKnownFaults() throws IOException {
    final KnownFaults.Verdict verdict =
        KnownFaults.compare(faults, KnownFaults.keys(Files.readAllLines(KNOWN)));
    assertTrue(verdict.passes(), verdict::report);
  }

  @Test
  @DisplayName("every shipped vault template is placed by some layout")
  void everyTemplateIsWalked() {
    assertFalse(faults.stream().anyMatch(fault -> fault.note().startsWith("no layout")));
  }

  @Test
  @DisplayName("the rise at the Bank front steps, read from the raw cells, is what the audit names")
  void bankFrontStepsFail() {
    final Template hall = library.template(BANK_HALL).orElseThrow();
    assertEquals("minecraft:quartz_stairs", blockAt(hall, 17, 0, 29));
    assertEquals(null, blockAt(hall, 17, 1, 29));
    assertEquals("minecraft:quartz_stairs", blockAt(hall, 17, 2, 28));
    assertTrue(keys.contains("STAIR_RISE " + BANK_HALL + " 17,0,29"));
    assertTrue(keys.contains("ENTRANCE_STEPS " + BANK_HALL + " 17,3,22"));
  }

  private static String blockAt(final Template template, final int x, final int y, final int z) {
    return template.blocks().stream()
        .filter(block -> block.x() == x && block.y() == y && block.z() == z)
        .map(Template.Block::name)
        .findFirst()
        .orElse(null);
  }

  @Test
  @DisplayName("the closet shutter can be walked around through the raw gap north of its wall")
  void bankClosetShutterFails() {
    final Template hall = library.template(BANK_HALL).orElseThrow();
    assertEquals("minecraft:quartz_bricks", blockAt(hall, 27, 3, 19));
    assertEquals("minecraft:air", blockAt(hall, 27, 3, 18));
    assertEquals("minecraft:air", blockAt(hall, 28, 3, 19));
    assertTrue(keys.contains("BARRIER_BYPASS " + BANK_HALL + " 27,3,20"));
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "DOOR_GAP vault/bank/plains/hall_a 17,3,23",
        "DOOR_GAP vault/bank/plains/hall_a 17,4,23",
        "DOOR_HOLE vault/bank/plains/hall_a 16,5,23"
      })
  @DisplayName("the holes in the Bank front door are named")
  void bankDoorGapsFail(final String key) {
    assertTrue(keys.contains(key));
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
}
