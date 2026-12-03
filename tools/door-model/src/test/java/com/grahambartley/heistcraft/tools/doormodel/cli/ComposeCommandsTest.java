package com.grahambartley.heistcraft.tools.doormodel.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ComposeCommandsTest {

  @TempDir Path root;

  private Path recipe(final String json) throws IOException {
    final Path recipe = root.resolve("test_door.json");
    Files.writeString(recipe, json);
    Files.createDirectories(root.resolve("assets"));
    return recipe;
  }

  private Args args(final Path recipe) {
    return Args.parse(
        "composeDoor",
        "--style",
        "test_door",
        "--recipe",
        recipe.toString(),
        "--assets",
        root.resolve("assets").toString());
  }

  @Test
  void composesTheRecipeIntoTheAssetsFolder() throws IOException {
    final Path recipe =
        recipe(
            "{\"particle\":\"minecraft:block/oak_planks\",\"parts\":"
                + "[{\"part\":\"slab\",\"material\":\"@v:block/oak_planks\"}]}");
    final String said = ComposeCommands.composeDoor(args(recipe));
    assertTrue(said.startsWith("test_door: wrote "), said);
    assertTrue(said.endsWith(" leaf pieces"), said);
    assertTrue(Files.isRegularFile(root.resolve("assets/door_leaves/test_door.json")));
  }

  @Test
  void namesAMissingRecipe() {
    final String message =
        assertThrows(
                UsageException.class,
                () -> ComposeCommands.composeDoor(args(root.resolve("none.json"))))
            .getMessage();
    assertTrue(message.startsWith("No recipe at "), message);
  }

  @Test
  void namesTheRecipeWhenAPartIsWrong() throws IOException {
    final Path recipe = recipe("{\"particle\":\"p\",\"parts\":[{\"part\":\"hinge\"}]}");
    final String message =
        assertThrows(UsageException.class, () -> ComposeCommands.composeDoor(args(recipe)))
            .getMessage();
    assertTrue(message.startsWith(recipe + ": No leaf part is called hinge"), message);
    assertEquals(false, Files.exists(root.resolve("assets/door_leaves/test_door.json")));
  }
}
