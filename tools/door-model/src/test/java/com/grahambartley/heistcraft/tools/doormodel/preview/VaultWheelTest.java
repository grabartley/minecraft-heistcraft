package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class VaultWheelTest {

  @TempDir Path root;

  private Stage stage;

  @BeforeEach
  void stageMechanism() {
    stage =
        new PreviewAssets(root)
            .texture("block/steel", 16, 16)
            .model(
                "block/mechanism/vault_collar",
                "{\"textures\":{\"all\":\"heistcraft:block/steel\"},\"elements\":[{\"from\":[6,6,7],"
                    + "\"to\":[10,10,9],\"faces\":{\"north\":{\"texture\":\"#all\"}}}]}")
            .model(
                "block/mechanism/vault_wheel",
                "{\"textures\":{\"all\":\"heistcraft:block/steel\"},\"elements\":[{\"from\":[6,6,7],"
                    + "\"to\":[10,10,9],\"faces\":{\"north\":{\"texture\":\"#all\"}},"
                    + "\"rotation\":{\"origin\":[8,8,8],\"axis\":\"z\",\"angle\":45}}]}")
            .model(
                "block/mechanism/vault_bolt",
                "{\"textures\":{\"all\":\"heistcraft:block/steel\"},\"elements\":["
                    + PreviewAssets.CUBE
                    + "]}")
            .stage();
  }

  @Test
  void laysCollarAndWheelFlatOnBothFacesAndBoltsTheEdge() {
    VaultWheel.stage(stage, 1, 1, 0L, false, 0.0);
    final List<Map<String, Object>> cubes = stage.elements();
    assertEquals(5, cubes.size());
    assertEquals(List.of(6.0, 15.0, 6.0), cubes.get(0).get("from"));
    assertEquals(List.of(10.0, 17.0, 10.0), cubes.get(0).get("to"));
    assertEquals(List.of(6.0, 11.0, 6.0), cubes.get(1).get("from"));
    assertEquals(List.of(10.0, 13.0, 10.0), cubes.get(1).get("to"));
    assertEquals(0L, Docs.map(Docs.map(cubes.get(0).get("faces")).get("down")).get("texture"));
    assertEquals(List.of(0L, 45L, 0L), cubes.get(2).get("rotation"));
    assertEquals(List.of(8.0, 16.0, 8.0), cubes.get(2).get("origin"));
    assertEquals(List.of(6L, 5.5, 0L), cubes.get(4).get("from"));
  }

  @Test
  void scalesWithTheLeafAndCentresOnATurnedLeaf() {
    VaultWheel.stage(stage, 3, 3, 96L, true, 0.0);
    assertEquals(List.of(68.0, 15.0, 20.0), stage.elements().get(0).get("from"));
    assertEquals(7, stage.elements().size());
  }

  @Test
  void standsWithTheLeafAndDropsTheBoltWhenOpen() {
    VaultWheel.stage(stage, 1, 1, 0L, false, 90.0);
    assertEquals(4, stage.elements().size());
    assertEquals(List.of(0L, 0L, 90.0), stage.elements().get(0).get("rotation"));
    assertEquals(List.of(45L, 0L, 0L), stage.elements().get(2).get("rotation"));
  }
}
