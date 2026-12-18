package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HatchStagerTest {

  @TempDir Path root;

  private PreviewAssets hatch() {
    return new PreviewAssets(root)
        .texture("block/oak", 16, 16)
        .texture("block/pine", 16, 16)
        .cell("oak_hatch_only_only", "heistcraft:block/oak")
        .cell("oak_hatch_only_first", "heistcraft:block/oak")
        .cell("oak_hatch_only_last", "heistcraft:block/pine")
        .cell("oak_hatch_hinge", "heistcraft:block/pine");
  }

  private static List<Object> froms(final Stage stage) {
    return stage.elements().stream().map(c -> c.get("from")).toList();
  }

  @Test
  void floorRingsTheOpeningAndShaftDropsBelowIt() {
    final Stage stage =
        new PreviewAssets(root)
            .vanillaTexture("block/oak_planks", 16, 16)
            .vanillaTexture("block/stone_bricks", 16, 16)
            .stage();
    HatchStager.stageFloor(stage, "block/oak_planks", "block/stone_bricks", 32L, 1, 1, 1, 1);
    assertEquals(16, stage.elements().size());
    assertEquals(List.of(16L, 0L, -16L), froms(stage).get(0));
    assertEquals(List.of(16L, -16L, -16L), froms(stage).get(8));
    assertEquals(2, stage.textures().size());
  }

  @ParameterizedTest
  @CsvSource({"true, oak", "false, pine"})
  void splitsEvenHatchesIntoTwoFacingLeaves(final boolean split, final String texture) {
    final Stage stage =
        hatch()
            .cell("oak_hatch_first_only", "heistcraft:block/pine")
            .cell("oak_hatch_last_only", "heistcraft:block/pine")
            .stage();
    HatchStager.stageHatch(stage, "oak_hatch", 2, 1, 0L, 0.0, split);
    assertEquals(List.of(List.of(0L, 0L, 0L), List.of(16L, 0L, 0L)), froms(stage));
    assertEquals(List.of(texture), stage.textures().stream().map(t -> t.get("name")).toList());
  }

  @Test
  void openHatchesStandOnRails() {
    final Stage stage = hatch().stage();
    HatchStager.stageHatch(stage, "oak_hatch", 1, 1, 0L, 45.0, true);
    assertEquals(2, stage.elements().size());
    assertEquals(List.of(0L, 0L, 45.0), stage.elements().get(0).get("rotation"));
    assertEquals(List.of(0L, 16L, 0L), stage.elements().get(0).get("origin"));
    assertEquals(null, stage.elements().get(1).get("rotation"));
  }

  @Test
  void aTurnedLeafCountsRowsFromTheFarEnd() {
    final Stage stage = hatch().stage();
    HatchStager.addLeaf(stage, "oak_hatch", 1, 2, 0L, 32L, true, 0.0);
    assertEquals(List.of(List.of(16L, 0L, 0L), List.of(16L, 0L, 16L)), froms(stage));
    assertEquals("pine", stage.textures().get(0).get("name"));
  }

  @Test
  void aComposedHatchStagesItsLeafPiecesWithRowsCountedFromTheFarEndWhenTurned() {
    final Stage stage =
        hatch()
            .cell("leaf/oak_hatch/near", "heistcraft:block/oak")
            .cell("leaf/oak_hatch/far", "heistcraft:block/pine")
            .leaves(
                "oak_hatch", "{\"hinged\":false,\"sizes\":{\"1x2\":{\"left\":[\"near\",\"far\"]}}}")
            .stage();
    HatchStager.addLeaf(stage, "oak_hatch", 1, 2, 0L, 32L, true, 0.0);
    assertEquals(List.of(List.of(16L, 0L, 0L), List.of(16L, 0L, 16L)), froms(stage));
    assertEquals("pine", stage.textures().get(0).get("name"));
  }

  @Test
  void railsRunAlongTheHinge() {
    final Stage stage = hatch().stage();
    HatchStager.addRails(stage, "oak_hatch", 2, 64L, 0L, true);
    assertEquals(List.of(List.of(48L, 0L, 0L), List.of(48L, 0L, 16L)), froms(stage));
  }
}
