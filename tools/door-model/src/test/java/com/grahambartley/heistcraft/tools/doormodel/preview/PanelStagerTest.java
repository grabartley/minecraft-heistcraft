package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.tools.doormodel.families.PanelDoors;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PanelStagerTest {

  @TempDir Path root;

  private Stage stage(final String style) {
    return new PreviewAssets(root)
        .texture("block/oak", 16, 16)
        .cell("leaf/" + style + "/piece", "heistcraft:block/oak", PreviewAssets.UV_CUBE)
        .leaves(
            style,
            "{\"sizes\":{\"1x1\":{\"left\":[\"piece\"]},\"2x1\":{\"left\":[\"piece\",\"piece\"]},"
                + "\"1x2\":{\"left\":[\"piece\",\"piece\"]}}}")
        .stage();
  }

  private static List<Object> corner(final Stage stage, final int index, final String key) {
    return Docs.list(stage.elements().get(index).get(key));
  }

  @Test
  void aClosedDoorStandsOneCellPerBlock() {
    final Stage stage = stage("automatic_door");
    PanelStager.stageClosed(stage, "automatic_door", 2, 1, 32L);
    assertEquals(List.of(32L, 0L, 0L), corner(stage, 0, "from"));
    assertEquals(List.of(48L, 0L, 0L), corner(stage, 1, "from"));
  }

  @Test
  void aRisingDoorIsCutAtTheHeadAndLifted() {
    final Stage stage = stage("automatic_door");
    PanelStager.stageMoved(stage, "automatic_door", PanelDoors.Motion.RISE, 1, 1, 0L, 0.5, 0);
    assertEquals(1, stage.elements().size());
    assertEquals(List.of(0L, 6.0, 0L), corner(stage, 0, "from"));
    assertEquals(List.of(16L, 16.0, 16L), corner(stage, 0, "to"));
  }

  @Test
  void aSlidingDoorKeepsOnlyThePartStillInTheOpening() {
    final Stage stage = stage("automatic_door");
    PanelStager.stageMoved(stage, "automatic_door", PanelDoors.Motion.SLIDE, 1, 1, 0L, 1, 0);
    assertEquals(List.of(0.0, 0L, 0L), corner(stage, 0, "from"));
    assertEquals(List.of(4.0, 16L, 16L), corner(stage, 0, "to"));
  }

  @Test
  void aPartingDoorMovesEachHalfToItsOwnSide() {
    final Stage stage = stage("automatic_door");
    PanelStager.stageMoved(stage, "automatic_door", PanelDoors.Motion.PART, 2, 1, 0L, 1, 0);
    assertEquals(List.of(0.0, 0L, 0L), corner(stage, 0, "from"));
    assertEquals(List.of(4.0, 16L, 16L), corner(stage, 0, "to"));
    assertEquals(List.of(28.0, 0L, 0L), corner(stage, 1, "from"));
    assertEquals(List.of(32.0, 16L, 16L), corner(stage, 1, "to"));
  }

  @Test
  void aHeadStaysInPlaceAboveTheMovingPart() {
    final Stage stage = stage("automatic_door");
    PanelStager.stageMoved(stage, "automatic_door", PanelDoors.Motion.RISE, 1, 1, 0L, 0, 0.25);
    assertEquals(2, stage.elements().size());
    assertEquals(List.of(16L, 12.0, 16L), corner(stage, 0, "to"));
    assertEquals(List.of(0L, 12.0, 0L), corner(stage, 1, "from"));
    assertEquals(List.of(16L, 16L, 16L), corner(stage, 1, "to"));
  }

  @Test
  void aLoweredDrawbridgeTurnsInwardAboutWhereItsSlabMeetsItsDeck() {
    final Stage stage = stage("drawbridge_door");
    PanelStager.stageLowered(stage, "drawbridge_door", 1, 2, 16L, 0.5);
    for (final Map<String, Object> cube : stage.elements()) {
      assertEquals(List.of(24L, 1.5, 14.5), cube.get("origin"));
      assertEquals(List.of(-45.0, 0L, 0L), cube.get("rotation"));
    }
    assertEquals(2, stage.elements().size());
  }
}
