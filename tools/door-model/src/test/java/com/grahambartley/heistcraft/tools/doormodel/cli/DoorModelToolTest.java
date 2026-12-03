package com.grahambartley.heistcraft.tools.doormodel.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DoorModelToolTest {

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

  private static String failure(final String line) {
    return assertThrows(UsageException.class, () -> DoorModelTool.run(Args.parse(line.split(" "))))
        .getMessage();
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "sliceDoor --style dutch_door --assets a --profile panel"
            + "|dutch_door is sliced by its own family, so -Pprofile does not apply.",
        "composeDoor|Missing -Pstyle. For example: -Pstyle=keep_door",
        "doorEdges --assets /no/such/assets"
            + "|No assets folder at /no/such/assets. Pass -Passets=<folder>, or run the task from the repo.",
        "sliceHatch --style h --assets a"
            + "|Missing -Pparticle. For example: -Pparticle=minecraft:block/oak_planks",
        "previewDoor --style barn_door --open upper|-Popen=upper is for dutch_door only.",
        "previewHatch --style h --degrees 91|-Pdegrees takes an angle from 0 to 90, not 91.0",
        "doorLineup --perRow 0|-PperRow takes a whole number of 1 or more, not 0",
        "previewSaloon --swing up|-Pswing takes one of [resting, forward, back], not up",
        "previewPanelDoor --style shoji_door --progress 2"
            + "|-Pprogress takes how far open the door is, from 0 to 1, not 2.0",
        "setupDoorArt|Unknown command setupDoorArt",
        "slicedoor|Unknown command slicedoor"
      })
  void eachCommandGoesToItsOwnHandler(final String line, final String message) {
    assertEquals(message, failure(line));
  }

  @Test
  void hardwareSheetIsRunToo() {
    final Path out = root.resolve("sheet.png");
    assertEquals(
        "wrote " + out, DoorModelTool.run(Args.parse("hardwareSheet", "--out", out.toString())));
  }

  @Test
  void doorMaterialsIsRunToo() {
    final Path out = root.resolve("m.json");
    assertEquals(
        "wrote " + out, DoorModelTool.run(Args.parse("doorMaterials", "--out", out.toString())));
  }

  @Test
  void mainPrintsTheResultLine() {
    final Path out = root.resolve("printed/m.json");
    final PrintStream real = System.out;
    final ByteArrayOutputStream captured = new ByteArrayOutputStream();
    System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
    try {
      DoorModelTool.main(new String[] {"doorMaterials", "--out", out.toString()});
    } finally {
      System.setOut(real);
    }
    assertEquals(
        "wrote " + out + System.lineSeparator(), captured.toString(StandardCharsets.UTF_8));
    assertTrue(Files.exists(out));
  }
}
