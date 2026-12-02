package com.grahambartley.heistcraft.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class VaultMechanismTest {

  @TempDir Path root;

  @ParameterizedTest
  @CsvSource({"1,2,0,1,0.0,8", "2,3,32,2,32.0,16", "3,3,0,1,16.0,16"})
  void putsACollarAndWheelAtEachLeafCentre(
      final int width,
      final int height,
      final long atX,
      final int leaves,
      final double firstX,
      final long y) {
    final Stage stage =
        new PreviewAssets(root)
            .texture("block/oak", 16, 16)
            .model(
                "block/mechanism/vault_wheel",
                "{\"textures\":{\"all\":\"heistcraft:block/oak\"},\"elements\":["
                    + PreviewAssets.CUBE
                    + "]}")
            .model(
                "block/mechanism/vault_collar",
                "{\"textures\":{\"all\":\"heistcraft:block/oak\"},\"elements\":["
                    + PreviewAssets.CUBE
                    + "]}")
            .stage();
    VaultMechanism.stage(stage, width, height, atX);
    assertEquals(leaves * 2, stage.elements().size());
    assertEquals(List.of(firstX, y, -8.5), stage.elements().get(0).get("from"));
    assertEquals(List.of(firstX, y, -9.5), stage.elements().get(1).get("from"));
  }
}
