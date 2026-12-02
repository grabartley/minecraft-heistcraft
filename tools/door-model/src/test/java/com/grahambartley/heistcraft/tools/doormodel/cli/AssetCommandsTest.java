package com.grahambartley.heistcraft.tools.doormodel.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AssetCommandsTest {

  @TempDir Path root;
  private CliFolders folders;

  @BeforeEach
  void setUp() {
    folders = new CliFolders(root);
  }

  @AfterEach
  void tearDown() {
    folders.close();
  }

  @Test
  void hardwareSheetWritesOnceThenLeavesMatchingPixelsAlone() {
    final Path out = root.resolve("out/door_hardware.png");
    final Args args = Args.parse("hardwareSheet", "--out", out.toString());
    assertEquals("wrote " + out, AssetCommands.hardwareSheet(args));
    assertTrue(Files.exists(out));
    assertEquals("unchanged, the pixels already match: " + out, AssetCommands.hardwareSheet(args));
  }

  @Test
  void hardwareSheetDefaultsToTheShippedSheet() {
    assertEquals(
        "src/main/resources/assets/heistcraft/textures/block/door_hardware.png",
        AssetCommands.HARDWARE_SHEET);
  }

  @Test
  void doorMaterialsWritesWhereAsked() {
    final Path out = root.resolve("out/materials.json");
    assertEquals(
        "wrote " + out,
        AssetCommands.doorMaterials(Args.parse("doorMaterials", "--out", out.toString())));
    assertTrue(JsonReader.object(out).containsKey("panels"));
  }

  @Test
  void doorMaterialsDefaultsToTheArtFolder() {
    final Path out = folders.art.resolve("door_materials.json");
    assertEquals("wrote " + out, AssetCommands.doorMaterials(Args.parse("doorMaterials")));
    assertTrue(Files.exists(out));
  }
}
