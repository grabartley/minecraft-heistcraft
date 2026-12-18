package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DoorStagerTest {

  @TempDir Path root;

  private Stage swingDoor() {
    final StringBuilder states = new StringBuilder("{\"variants\":{");
    String separator = "";
    for (final String hinge : List.of("left", "right")) {
      for (final String open : List.of("false", "true")) {
        states
            .append(separator)
            .append("\"facing=south,hinge=")
            .append(hinge)
            .append(",open=")
            .append(open)
            .append("\":{\"model\":\"heistcraft:block/leaf_")
            .append(hinge)
            .append("\"")
            .append(open.equals("true") ? ",\"y\":90" : "")
            .append("}");
        separator = ",";
      }
    }
    return new PreviewAssets(root)
        .texture("block/oak", 16, 16)
        .texture("block/pine", 16, 16)
        .cell("leaf_left", "heistcraft:block/pine")
        .cell("leaf_right", "heistcraft:block/oak")
        .blockstate("swing", states.append("}}").toString())
        .stage();
  }

  private static List<Object> froms(final Stage stage) {
    return stage.elements().stream().map(c -> c.get("from")).toList();
  }

  @Test
  void wallsRingTheOpeningButLeaveItClear() {
    final Stage stage = new PreviewAssets(root).vanillaTexture("block/stone", 16, 16).stage();
    DoorStager.stageWall(stage, "block/stone", 1, 2, 32L);
    assertEquals(10, stage.elements().size());
    assertFalse(froms(stage).contains(List.of(32L, 0L, 0L)));
    assertFalse(froms(stage).contains(List.of(32L, 16L, 0L)));
  }

  @ParameterizedTest
  @CsvSource({"true, 2", "false, 1"})
  void splitsEvenSwingDoorsIntoTwoLeaves(final boolean split, final int textures) {
    final Stage stage = swingDoor();
    DoorStager.stageDoor(stage, "swing", 2, 1, 0L, Opening.CLOSED, split, Optional.empty());
    assertEquals(List.of(List.of(0L, 0L, 0L), List.of(16L, 0L, 0L)), froms(stage));
    assertEquals(textures, stage.textures().size());
  }

  @Test
  void opensEachLeafAboutItsHinge() {
    final Stage stage = swingDoor();
    DoorStager.stageDoor(stage, "swing", 4, 1, 16L, Opening.OPEN, true, Optional.empty());
    assertEquals(
        List.of(
            List.of(16L, 0L, 0L),
            List.of(16L, 0L, 16L),
            List.of(64L, 0L, 16L),
            List.of(64L, 0L, 0L)),
        froms(stage));
  }

  @ParameterizedTest
  @CsvSource({"CLOSED, gold", "OPEN, iron"})
  void aStyleWithWholeLeavesDrawsThePieceItsIndexNames(final Opening opening, final String drawn) {
    new PreviewAssets(root)
        .texture("block/gold", 16, 16)
        .texture("block/iron", 16, 16)
        .cell("leaf/swing/right_piece", "heistcraft:block/gold")
        .cell("leaf/swing/left_piece", "heistcraft:block/iron")
        .leaves(
            "swing",
            "{\"sizes\":{\"1x1\":{\"left\":[\"left_piece\"],\"right\":[\"right_piece\"]}}}");
    final Stage stage = swingDoor();
    DoorStager.stageDoor(stage, "swing", 1, 1, 0L, opening, true, Optional.empty());
    assertEquals(1, stage.elements().size());
    assertEquals(drawn, stage.textures().get(0).get("name"));
  }

  @Test
  void theFlapCellDrawsItsFlapCutAndTheShutFlap() {
    new PreviewAssets(root)
        .texture("block/gold", 16, 16)
        .texture("block/iron", 16, 16)
        .texture("block/copper", 16, 16)
        .cell("leaf/swing/right_piece", "heistcraft:block/gold")
        .cell("leaf/swing/flap_right", "heistcraft:block/iron")
        .cell("mechanism/pet_flap", "heistcraft:block/copper")
        .leaves(
            "swing",
            "{\"sizes\":{\"1x1\":{\"left\":[\"left_piece\"],\"right\":[\"right_piece\"],"
                + "\"flap\":{\"left\":[\"flap_left\"],\"right\":[\"flap_right\"]}}}}");
    final Stage stage = swingDoor();
    DoorStager.stageDoor(stage, "swing", 1, 1, 0L, Opening.CLOSED, true, Optional.of("shut"));
    assertEquals(2, stage.elements().size());
    assertEquals(
        List.of("iron", "copper"), stage.textures().stream().map(t -> t.get("name")).toList());
  }

  @ParameterizedTest
  @CsvSource({"forward, 45", "back, -45"})
  void aSwungFlapTurnsAboutItsHingeOverTheFlapCut(final String state, final double angle) {
    new PreviewAssets(root)
        .texture("block/iron", 16, 16)
        .texture("block/copper", 16, 16)
        .cell("leaf/swing/flap_right", "heistcraft:block/iron")
        .cell("mechanism/pet_flap", "heistcraft:block/copper")
        .leaves(
            "swing",
            "{\"sizes\":{\"1x1\":{\"left\":[\"a\"],\"right\":[\"b\"],"
                + "\"flap\":{\"left\":[\"flap_left\"],\"right\":[\"flap_right\"]}}}}");
    final Stage stage = swingDoor();
    DoorStager.stageDoor(stage, "swing", 1, 1, 0L, Opening.CLOSED, true, Optional.of(state));
    assertEquals(2, stage.elements().size());
    final Map<String, Object> flap = stage.elements().get(1);
    assertEquals(List.of(-angle, 0L, 0L), flap.get("rotation"));
    assertEquals(List.of(8.0, 7.0, 1.5), flap.get("origin"));
  }

  @SuppressWarnings("unchecked")
  @ParameterizedTest
  @CsvSource({"false, left", "false, right", "true, left", "true, right"})
  void aComposedLeafTurnsAsTheShippedVaultDoorTurnsItsCells(
      final boolean opened, final String hingeSide) {
    final Map<String, Object> variants =
        (Map<String, Object>)
            JsonReader.object(
                    Path.of(
                        "../../src/main/resources/assets/heistcraft/blockstates/vault_door.json"))
                .get("variants");
    final Map<String, Object> cell =
        (Map<String, Object>)
            variants.get(
                "column=only,facing=south,hinge="
                    + hingeSide
                    + ",open="
                    + opened
                    + ",segment=bottom");
    assertEquals(
        ((Number) cell.getOrDefault("y", 0L)).longValue(), DoorStager.leafTurn(opened, hingeSide));
  }

  @Test
  void aShutFlapIsLeftAsItIs() {
    final Map<String, Object> flap = Map.of("elements", List.of());
    assertSame(flap, DoorStager.swung(flap, "shut"));
  }

  @Test
  void aFlapStateItDoesNotKnowIsRefused() {
    assertThrows(
        IllegalArgumentException.class,
        () -> DoorStager.swung(Map.of("elements", List.of()), "open"));
  }

  @Test
  void picksPanelCellsBySegmentAndColumn() {
    final Stage stage =
        new PreviewAssets(root)
            .texture("block/oak", 16, 16)
            .texture("block/pine", 16, 16)
            .cell("bottom", "heistcraft:block/oak")
            .cell("top", "heistcraft:block/pine")
            .blockstate(
                "panel",
                "{\"variants\":{"
                    + "\"facing=south,segment=bottom,column=only\":"
                    + "[{\"model\":\"heistcraft:block/bottom\"}],"
                    + "\"facing=south,segment=top,column=only\":"
                    + "{\"model\":\"heistcraft:block/top\",\"y\":180}"
                    + "}}")
            .stage();
    DoorStager.stageDoor(stage, "panel", 1, 2, 48L, Opening.OPEN, true, Optional.empty());
    assertEquals(List.of(List.of(48L, 0L, 0L), List.of(48L, 16L, 0L)), froms(stage));
    assertEquals(
        1L, Docs.map(Docs.map(stage.elements().get(1).get("faces")).get("south")).get("texture"));
  }
}
