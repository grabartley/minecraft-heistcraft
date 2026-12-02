package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class JigsawAssemblerTest {

  private static Template.Block jig(
      final int x,
      final int y,
      final int z,
      final String name,
      final String target,
      final String pool,
      final String facing) {
    return new Template.Block(
        x,
        y,
        z,
        "minecraft:jigsaw",
        Map.of(),
        new Template.Jigsaw(name, target, pool, "minecraft:air", "aligned", facing, "up"));
  }

  private static Template piece(final String path, final int size, final Template.Block... blocks) {
    return new Template(path, size, size, size, List.of(blocks), List.of());
  }

  private static final StructureDef DEF =
      new StructureDef("test", "mod:start", 3, OptionalInt.empty(), false);

  private static TemplateLibrary library(final Template... templates) {
    final Map<String, Template> byPath = new java.util.HashMap<>();
    for (final Template template : templates) {
      byPath.put(template.path(), template);
    }
    return new TemplateLibrary(
        byPath,
        Map.of("mod:rooms", List.of("room_a", "room_b"), "mod:start", List.of("hall")),
        List.of(DEF));
  }

  @Test
  @DisplayName("a child sits with its jigsaw on the cell the parent jigsaw faces")
  void placesAChildOnTheJigsaw() {
    final Template hall = piece("hall", 5, jig(4, 2, 2, "a", "b", "mod:rooms", "east"));
    final Template room = piece("room_a", 3, jig(0, 1, 1, "b", "a", "minecraft:empty", "west"));
    final Layout layout = new JigsawAssembler(library(hall, room)).assemble(DEF, hall, 0);
    final PlacedPiece child = layout.pieces().get(1);
    assertEquals(5, child.originX());
    assertEquals(1, child.originY());
    assertEquals(1, child.originZ());
    assertEquals(0, child.turns());
  }

  @Test
  @DisplayName("a child turns so its jigsaw faces back at the parent")
  void turnsAChild() {
    final Template hall = piece("hall", 5, jig(4, 2, 2, "a", "b", "mod:rooms", "east"));
    final Template room = piece("room_a", 3, jig(1, 1, 0, "b", "a", "minecraft:empty", "north"));
    final PlacedPiece child =
        new JigsawAssembler(library(hall, room)).assemble(DEF, hall, 0).pieces().get(1);
    assertEquals(3, child.turns());
    final int[] joint = child.world(1, 1, 0);
    assertEquals(5, joint[0]);
    assertEquals(2, joint[2]);
  }

  @Test
  @DisplayName("the pick chooses which element of a pool comes first")
  void pickChoosesAVariant() {
    final Template hall = piece("hall", 5, jig(4, 2, 2, "a", "b", "mod:rooms", "east"));
    final Template roomA = piece("room_a", 3, jig(0, 1, 1, "b", "a", "minecraft:empty", "west"));
    final Template roomB = piece("room_b", 3, jig(0, 1, 1, "b", "a", "minecraft:empty", "west"));
    final JigsawAssembler assembler = new JigsawAssembler(library(hall, roomA, roomB));
    assertEquals("room_a", assembler.assemble(DEF, hall, 0).pieces().get(1).template().path());
    assertEquals("room_b", assembler.assemble(DEF, hall, 1).pieces().get(1).template().path());
  }

  @Test
  @DisplayName("a jigsaw with nothing that fits is a named fault")
  void noFitIsAProblem() {
    final Template hall = piece("hall", 5, jig(4, 2, 2, "a", "wrong", "mod:rooms", "east"));
    final Template room = piece("room_a", 3, jig(0, 1, 1, "b", "a", "minecraft:empty", "west"));
    final Layout layout = new JigsawAssembler(library(hall, room)).assemble(DEF, hall, 0);
    assertEquals(1, layout.pieces().size());
    assertEquals(AuditRule.ASSEMBLY, layout.problems().getFirst().rule());
  }

  @Test
  @DisplayName("assembly stops at the depth of the structure")
  void depthIsLimited() {
    final StructureDef shallow = new StructureDef("s", "mod:start", 0, OptionalInt.empty(), false);
    final Template hall = piece("hall", 5, jig(4, 2, 2, "a", "b", "mod:rooms", "east"));
    final Template room = piece("room_a", 3, jig(0, 1, 1, "b", "a", "minecraft:empty", "west"));
    assertTrue(
        new JigsawAssembler(library(hall, room)).assemble(shallow, hall, 0).problems().isEmpty());
    assertEquals(
        1, new JigsawAssembler(library(hall, room)).assemble(shallow, hall, 0).pieces().size());
  }
}
