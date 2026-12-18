package com.grahambartley.heistcraft.tools.doormodel.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PreviewCommandsTest {

  private static final String DOOR_STATE =
      "{\"variants\":{\"facing=south,segment=bottom,column=only\":"
          + "{\"model\":\"heistcraft:block/panel\"}}}";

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

  private String run(final String... argv) {
    return DoorModelTool.run(Args.parse(argv));
  }

  private String withAssets(final String command, final String... options) {
    return run(
        Stream.concat(Stream.of(command, "--assets", folders.assets.toString()), Stream.of(options))
            .toArray(String[]::new));
  }

  private static String failure(final Runnable call) {
    return assertThrows(UsageException.class, call::run).getMessage();
  }

  private Path preview(final String name) {
    return folders.art.resolve("previews/" + name + ".bbmodel");
  }

  private void saloonStates() {
    final StringBuilder states = new StringBuilder("{\"variants\":{");
    String separator = "";
    for (final String swing : new String[] {"resting", "forward", "back"}) {
      for (final String half : new String[] {"lower", "upper"}) {
        for (final String hinge : new String[] {"left", "right"}) {
          states
              .append(separator)
              .append("\"facing=south,half=")
              .append(half)
              .append(",hinge=")
              .append(hinge)
              .append(",swing=")
              .append(swing)
              .append("\":{\"model\":\"heistcraft:block/leaf\"}");
          separator = ",";
        }
      }
    }
    folders.cell("leaf").blockstate("saloon_door", states.append("}}").toString());
  }

  @Test
  void previewDoorStandsOneDoorPerSize() {
    folders.cell("panel").blockstate("panel_door", DOOR_STATE);
    final Path out = root.resolve("out/door.bbmodel");
    assertEquals(
        out + " 2 cubes",
        withAssets(
            "previewDoor", "--style", "panel_door", "--sizes", "1x1,1x1", "--out", out.toString()));
    assertTrue(Files.exists(out));
  }

  @Test
  void previewDoorWritesToThePreviewsFolderByDefault() {
    folders.cell("panel").blockstate("panel_door", DOOR_STATE);
    assertEquals(
        preview("panel_door") + " 1 cubes",
        withAssets("previewDoor", "--style", "panel_door", "--sizes", "1x1"));
  }

  @ParameterizedTest
  @CsvSource({
    "barn_door, flap, back, '-Pflap is for pet_door only.'",
    "pet_door, flap, wobble, '-Pflap takes one of [shut, forward, back], not wobble'",
    "barn_door, mechanism, true, '-Pmechanism is for vault_door only.'",
    "vault_door, mechanism, on, '-Pmechanism takes true or false, not on'",
    "barn_door, dyes, red, '-Pdyes is for stained_glass_door only.'",
    "barn_door, open, upper, '-Popen=upper is for dutch_door only.'",
    "barn_door, sizes, 0x2, '-Psizes takes sizes such as -Psizes=1x2,2x3,3x3,4x4,5x5, not 0x2'",
    "barn_door, noSplit, maybe, '-PnoSplit takes true or false, not maybe'"
  })
  void previewDoorRejectsBadOptions(
      final String style, final String key, final String value, final String message) {
    assertEquals(
        message, failure(() -> withAssets("previewDoor", "--style", style, "--" + key, value)));
  }

  @Test
  void previewDoorNeedsAStyleAndAnAssetsFolder() {
    assertEquals(
        "Missing -Pstyle. For example: -Pstyle=barn_door", failure(() -> run("previewDoor")));
    assertEquals(
        "No assets folder at "
            + Path.of(Inputs.SHIPPED_ASSETS).toAbsolutePath()
            + ". Pass -Passets=<folder>, or run the task from the repo.",
        failure(() -> run("previewDoor", "--style", "barn_door")));
  }

  @ParameterizedTest
  @CsvSource({"resting, saloon_door", "forward, saloon_door_forward", "back, saloon_door_back"})
  void previewSaloonNamesItsFileAfterTheSwing(final String swing, final String name) {
    saloonStates();
    assertEquals(preview(name) + " 6 cubes", withAssets("previewSaloon", "--swing", swing));
  }

  @Test
  void previewSaloonDefaultsToResting() {
    saloonStates();
    assertEquals(preview("saloon_door") + " 6 cubes", withAssets("previewSaloon"));
  }

  @Test
  void previewSaloonRejectsAnUnknownSwing() {
    assertEquals(
        "-Pswing takes one of [resting, forward, back], not sideways",
        failure(() -> withAssets("previewSaloon", "--swing", "sideways")));
    assertEquals(
        "No assets folder at "
            + Path.of(Inputs.SHIPPED_ASSETS).toAbsolutePath()
            + ". Pass -Passets=<folder>, or run the task from the repo.",
        failure(() -> run("previewSaloon")));
  }

  @Test
  void doorLineupStandsEveryDoorBlockstateByDefault() {
    folders
        .cell("panel")
        .blockstate("panel_door", DOOR_STATE)
        .blockstate("other_door", DOOR_STATE)
        .blockstate("oak_hatch", DOOR_STATE);
    assertEquals(preview("lineup") + " 2 cubes", withAssets("doorLineup", "--size", "1x1"));
  }

  @Test
  void doorLineupStandsTheChosenStyles() {
    folders.cell("panel").blockstate("panel_door", DOOR_STATE);
    final Path out = root.resolve("out/lineup.bbmodel");
    assertEquals(
        out + " 3 cubes",
        withAssets(
            "doorLineup",
            "--size",
            "1x1",
            "--styles",
            "panel_door,panel_door=oak=birch,panel_door",
            "--out",
            out.toString()));
  }

  @ParameterizedTest
  @CsvSource({
    "perRow, 0, '-PperRow takes a whole number of 1 or more, not 0'",
    "perRow, many, '-PperRow takes a whole number, not many'",
    "size, '1x2,2x3', '-Psize takes one size such as -Psize=1x2, not 1x2,2x3'",
    "styles, a=b, '-Pstyles takes styles, each optionally with a texture swap, such as "
        + "-Pstyles=barn_door,sandstone_door=sandstone=red_sandstone, not a=b'"
  })
  void doorLineupRejectsBadOptions(final String key, final String value, final String message) {
    assertEquals(message, failure(() -> withAssets("doorLineup", "--" + key, value)));
  }

  @Test
  void previewHatchWritesToThePreviewsFolderByDefault() {
    folders
        .cell("oak_hatch_only_only")
        .cell("oak_hatch_hinge")
        .vanillaTexture("oak_planks")
        .vanillaTexture("stone_bricks");
    final String result = withAssets("previewHatch", "--style", "oak_hatch", "--sizes", "1x1");
    assertTrue(result.matches("\\Q" + preview("oak_hatch") + "\\E \\d+ cubes"), result);
    assertTrue(Files.exists(preview("oak_hatch")));
  }

  @ParameterizedTest
  @CsvSource({
    "degrees, -1, '-Pdegrees takes an angle from 0 to 90, not -1.0'",
    "degrees, 90.5, '-Pdegrees takes an angle from 0 to 90, not 90.5'",
    "degrees, wide, '-Pdegrees takes a number, not wide'",
    "ring, 1.5, '-Pring takes a whole number, not 1.5'",
    "ring, -1, '-Pring takes a whole number of 0 or more, not -1'",
    "shaft, -2, '-Pshaft takes a whole number of 0 or more, not -2'",
    "shaft, deep, '-Pshaft takes a whole number, not deep'",
    "underside, up, '-Punderside takes true or false, not up'",
    "sizes, 3, '-Psizes takes sizes such as -Psizes=1x1,2x2,3x3,4x4,5x5, not 3'"
  })
  void previewHatchRejectsBadOptions(final String key, final String value, final String message) {
    assertEquals(
        message,
        failure(() -> withAssets("previewHatch", "--style", "oak_hatch", "--" + key, value)));
  }

  @Test
  void previewHatchNeedsAStyle() {
    assertEquals(
        "Missing -Pstyle. For example: -Pstyle=oak_hatch", failure(() -> run("previewHatch")));
  }

  @ParameterizedTest
  @CsvSource({"0, 0", "0.5, 50", "1, 100"})
  void previewPanelDoorNamesItsFileAfterTheProgress(final String progress, final int percent) {
    folders
        .cell("leaf/curtain_door/piece")
        .leaves("curtain_door", "{\"hinged\":false,\"sizes\":{\"1x1\":{\"left\":[\"piece\"]}}}")
        .vanillaTexture("oak_planks")
        .vanillaTexture("stone");
    final Path out = preview("curtain_door_stage_" + percent);
    final String result =
        withAssets(
            "previewPanelDoor",
            "--style",
            "curtain_door",
            "--sizes",
            "1x1",
            "--progress",
            progress);
    assertTrue(result.matches("\\Q" + out + "\\E \\d+ cubes"), result);
    assertTrue(Files.exists(out));
  }

  @ParameterizedTest
  @CsvSource({
    "style, barn_door, '-Pstyle takes a panel door, one of [automatic_door, curtain_door, "
        + "drawbridge_door, portcullis_door, roller_shutter_door, shoji_door], not barn_door'",
    "progress, -0.1, '-Pprogress takes how far open the door is, from 0 to 1, not -0.1'",
    "progress, 1.5, '-Pprogress takes how far open the door is, from 0 to 1, not 1.5'",
    "tint, '1,2', '-Ptint takes red,green,blue from 0 to 255, such as -Ptint=200,60,60, not 1,2'",
    "sizes, 1x, '-Psizes takes sizes such as -Psizes=1x2,3x3,5x5, not 1x'"
  })
  void previewPanelDoorRejectsBadOptions(
      final String key, final String value, final String message) {
    assertEquals(
        message,
        failure(() -> withAssets("previewPanelDoor", "--style", "shoji_door", "--" + key, value)));
  }

  @Test
  void previewPanelDoorNeedsAStyle() {
    assertEquals(
        "Missing -Pstyle. For example: -Pstyle=shoji_door", failure(() -> run("previewPanelDoor")));
  }
}
