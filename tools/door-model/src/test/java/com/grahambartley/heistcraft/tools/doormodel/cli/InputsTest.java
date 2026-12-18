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
