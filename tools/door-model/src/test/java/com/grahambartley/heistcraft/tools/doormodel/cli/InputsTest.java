package com.grahambartley.heistcraft.tools.doormodel.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class InputsTest {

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

  private static String failure(final Runnable call) {
    return assertThrows(UsageException.class, call::run).getMessage();
  }

  @Test
  void assetsTakesAFolderThatExists() {
    assertEquals(
        folders.assets, Inputs.assets(Args.parse("x", "--assets", folders.assets.toString())));
  }

  @Test
  void assetsNamesTheMissingFolderInFull() {
    assertEquals(
        "No assets folder at "
            + Path.of("nowhere").toAbsolutePath()
            + ". Pass -Passets=<folder>, or run the task from the repo.",
        failure(() -> Inputs.assets(Args.parse("x", "--assets", "nowhere"))));
  }

  @Test
  void assetsDefaultsToTheShippedFolder() {
    assertEquals(
        "No assets folder at "
            + Path.of("src/main/resources/assets/heistcraft").toAbsolutePath()
            + ". Pass -Passets=<folder>, or run the task from the repo.",
        failure(() -> Inputs.assets(Args.parse("x"))));
  }

  @Test
  void projectLoadsTheGivenFile() throws IOException {
    final Path file = root.resolve("p.bbmodel");
    Files.writeString(file, "{\"elements\":[{\"from\":[0,0,0]}]}");
    assertEquals(
        1, Inputs.project(Args.parse("x", "--project", file.toString()), "s").elements().size());
  }

  @Test
  void projectDefaultsToTheArtFolderAndNamesItWhenMissing() {
    assertEquals(
        "No project at "
            + folders.art.resolve("barn_door/barn_door.bbmodel")
            + ". Pass -Pproject=<file.bbmodel>, or create that project.",
        failure(() -> Inputs.project(Args.parse("x"), "barn_door")));
  }

  @Test
  void projectNamesARelativePathInFull() {
    assertEquals(
        "No project at "
            + Path.of("p.bbmodel").toAbsolutePath()
            + ". Pass -Pproject=<file.bbmodel>, or create that project.",
        failure(() -> Inputs.project(Args.parse("x", "--project", "p.bbmodel"), "s")));
  }

  @Test
  void sourceNamesTheStyleAndTheMissingFile() throws IOException {
    final Path present = Files.writeString(root.resolve("flap.json"), "{}");
    Inputs.source("pet_door", present);
    assertEquals(
        "pet_door is sliced from " + root.resolve("gone.json") + ", which is missing.",
        failure(() -> Inputs.source("pet_door", root.resolve("gone.json"))));
  }

  @Test
  void vanillaSaysToRunSetupWhenTheFolderIsMissing() throws IOException {
    assertEquals(folders.vanilla, Inputs.vanilla());
    Files.delete(folders.vanilla);
    assertEquals(
        "No vanilla textures at "
            + folders.vanilla
            + ". Run ./gradlew :tools:door-model:setupDoorArt first.",
        failure(Inputs::vanilla));
  }
}
