package com.grahambartley.heistcraft.tools.doormodel.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SliceCommandsTest {

  private static final String SWING =
      """
      {"textures":[{"name":"block/oak.png"}],"elements":[
        {"name":"stile","from":[0,0,0],"to":[3,48,4],"faces":{
          "north":{"uv":[0,0,3,16],"texture":0},"west":{"uv":[0,0,4,16],"texture":0}}}]}""";

  @TempDir Path root;
  private CliFolders folders;
  private Path project;

  @BeforeEach
  void setUp() {
    folders = new CliFolders(root);
    project = CliFolders.write(root.resolve("projects/vault_door.bbmodel"), SWING);
  }

  @AfterEach
  void tearDown() {
    folders.close();
  }

  private String run(final String... argv) {
    return DoorModelTool.run(Args.parse(argv));
  }

  private String slice(final String... options) {
    final List<String> argv =
        Stream.concat(
                Stream.of(
                    "sliceDoor",
                    "--style",
                    "vault_door",
                    "--assets",
                    folders.assets.toString(),
                    "--project",
                    project.toString()),
                Stream.of(options))
            .toList();
    return run(argv.toArray(String[]::new));
  }

  private static String failure(final Runnable call) {
    return assertThrows(UsageException.class, call::run).getMessage();
  }

  private Map<String, Object> model(final String name) {
    return JsonReader.object(folders.assets.resolve("models/block/" + name + ".json"));
  }

  private List<String> written() throws IOException {
    try (Stream<Path> files = Files.list(folders.assets.resolve("models/block"))) {
      return files.map(p -> p.getFileName().toString()).sorted().toList();
    }
  }

  @Test
  @SuppressWarnings("unchecked")
  void aSwingDoorWritesFourModelsPerCellBehindItsPanelThenPullsInTheEdges() throws IOException {
    final String result = slice();
    assertTrue(
        result.matches("vault_door: wrote 48 models; edge pull-in changed \\d+ models"), result);
    assertEquals(48, written().size());
    assertTrue(written().contains("vault_door_top_last_right_open.json"));
    assertEquals(
        "minecraft:block/iron_block",
        ((Map<String, Object>) model("vault_door_bottom_first_left").get("textures")).get("panel"));
    assertEquals(
        "edge pull-in changed 0 models", run("doorEdges", "--assets", folders.assets.toString()));
  }

  @Test
  void aMissingProjectFailsBeforeAnythingIsWritten() {
    project = root.resolve("projects/missing.bbmodel");
    assertEquals(
        "No project at " + project + ". Pass -Pproject=<file.bbmodel>, or create that project.",
        failure(() -> slice()));
    assertFalse(Files.exists(folders.assets.resolve("models")));
  }

  @Test
  void sliceDoorNeedsAStyleAnAssetsFolderAndAProject() {
    assertEquals(
        "Missing -Pstyle. For example: -Pstyle=vault_door", failure(() -> run("sliceDoor")));
    final Path missing = root.resolve("missing");
    assertEquals(
        "No assets folder at "
            + missing
            + ". Pass -Passets=<folder>, or run the task from the repo.",
        failure(() -> run("sliceDoor", "--style", "vault_door", "--assets", missing.toString())));
    assertEquals(
        "No project at "
            + folders.art.resolve("vault_door/vault_door.bbmodel")
            + ". Pass -Pproject=<file.bbmodel>, or create that project.",
        failure(
            () ->
                run("sliceDoor", "--style", "vault_door", "--assets", folders.assets.toString())));
  }

  @Test
  void sliceDoorRefusesAStyleWithNoRecipeAndNoPanel() {
    assertEquals(
        "test_door has no recipe and no panel in DoorMaterials, so it cannot be sliced.",
        failure(
            () ->
                run(
                    "sliceDoor",
                    "--style",
                    "test_door",
                    "--assets",
                    folders.assets.toString(),
                    "--project",
                    project.toString())));
  }

  @Test
  void doorEdgesOnAnEmptyFolderChangesNothing() {
    assertEquals(
        "edge pull-in changed 0 models", run("doorEdges", "--assets", folders.assets.toString()));
    assertEquals(
        "No assets folder at "
            + Path.of(Inputs.SHIPPED_ASSETS).toAbsolutePath()
            + ". Pass -Passets=<folder>, or run the task from the repo.",
        failure(() -> run("doorEdges")));
  }

  private static String hatchCube(final String name, final String from, final String to) {
    final String faces =
        Stream.of("north", "east", "south", "west", "up", "down")
            .map(f -> "\"" + f + "\":{\"uv\":[0,0,16,16],\"texture\":0}")
            .collect(Collectors.joining(","));
    return "{\"name\":\""
        + name
        + "\",\"from\":"
        + from
        + ",\"to\":"
        + to
        + ",\"faces\":{"
        + faces
        + "}}";
  }

  @Test
  void sliceHatchWritesTheHatchModels() {
    final Path hatch =
        CliFolders.write(
            root.resolve("projects/vault_hatch.bbmodel"),
            "{\"resolution\":{\"width\":16,\"height\":16},"
                + "\"textures\":[{\"name\":\"oak.png\",\"width\":16,\"height\":16}],"
                + "\"elements\":["
                + String.join(
                    ",",
                    hatchCube("panel", "[0,0,0]", "[48,3,48]"),
                    hatchCube("solo", "[64,0,64]", "[80,3,80]"),
                    hatchCube("rail #rail", "[96,0,0]", "[98,16,2]"),
                    hatchCube("badge #item", "[128,0,0]", "[130,2,2]"))
                + "]}");
    assertEquals(
        "vault_hatch: wrote 17 models",
        run(
            "sliceHatch",
            "--style",
            "vault_hatch",
            "--particle",
            "minecraft:block/oak_planks",
            "--assets",
            folders.assets.toString(),
            "--project",
            hatch.toString()));
    assertTrue(Files.exists(folders.assets.resolve("blockstates/vault_hatch.json")));
  }

  @Test
  void sliceHatchRefusesAStyleWithARecipe() {
    final Path recipe = CliFolders.write(root.resolve("recipes/oak_hatch.json"), "{}");
    assertEquals(
        "oak_hatch is composed from its recipe, so run composeDoor for it.",
        failure(
            () ->
                run(
                    "sliceHatch",
                    "--style",
                    "oak_hatch",
                    "--particle",
                    "minecraft:block/oak_planks",
                    "--assets",
                    folders.assets.toString(),
                    "--recipe",
                    recipe.toString())));
  }

  @Test
  void sliceDoorRefusesAStyleWithARecipe() {
    final Path recipe = CliFolders.write(root.resolve("recipes/keep_door.json"), "{}");
    assertEquals(
        "keep_door is composed from its recipe, so run composeDoor for it.",
        failure(
            () ->
                run(
                    "sliceDoor",
                    "--style",
                    "keep_door",
                    "--assets",
                    folders.assets.toString(),
                    "--recipe",
                    recipe.toString())));
  }

  @Test
  void sliceHatchNeedsAStyleAParticleAndAssets() {
    assertEquals(
        "Missing -Pstyle. For example: -Pstyle=vault_hatch", failure(() -> run("sliceHatch")));
    assertEquals(
        "Missing -Pparticle. For example: -Pparticle=minecraft:block/oak_planks",
        failure(() -> run("sliceHatch", "--style", "vault_hatch")));
    assertEquals(
        "No assets folder at "
            + Path.of("a").toAbsolutePath()
            + ". Pass -Passets=<folder>, or run the task from the repo.",
        failure(
            () ->
                run(
                    "sliceHatch",
                    "--style",
                    "vault_hatch",
                    "--particle",
                    "minecraft:block/oak_planks",
                    "--assets",
                    "a")));
  }

  @ParameterizedTest
  @ValueSource(strings = {"sliceDoor", "sliceHatch"})
  void theProjectDefaultsToTheArtFolder(final String command) {
    final Path art = folders.art.resolve("vault_door/vault_door.bbmodel");
    CliFolders.write(art, SWING);
    final String result =
        run(
            command,
            "--style",
            "vault_door",
            "--assets",
            folders.assets.toString(),
            "--particle",
            "minecraft:block/oak_planks");
    assertTrue(result.startsWith("vault_door: wrote "), result);
  }
}
