package com.grahambartley.moredoors.tools.doormodel.preview;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class PreviewPathsTest {

  private static final Path HOME = Path.of(System.getProperty("user.home"));

  @Test
  void vanillaDefaultsToTheUnpackedAssetsUnderHome() {
    assertEquals(
        HOME.resolve("blockbench/more_doors/vanilla/assets"), PreviewPaths.DEFAULT_VANILLA);
  }

  @Test
  void defaultOutNamesAPreviewModel() {
    assertEquals(
        HOME.resolve("blockbench/more_doors/previews/oak_door.bbmodel"),
        PreviewPaths.defaultOut("oak_door"));
  }
}
