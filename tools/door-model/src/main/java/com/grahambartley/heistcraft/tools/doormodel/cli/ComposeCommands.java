package com.grahambartley.heistcraft.tools.doormodel.cli;

import com.grahambartley.heistcraft.tools.common.JsonReader;
import com.grahambartley.heistcraft.tools.doormodel.compose.LeafWriter;
import java.nio.file.Files;
import java.nio.file.Path;

final class ComposeCommands {

  static final String RECIPES = "tools/door-model/recipes";

  private ComposeCommands() {}

  static String composeDoor(final Args args) {
    final String style = args.required("style", "keep_door");
    final Path recipe = Path.of(args.optional("recipe", RECIPES + "/" + style + ".json"));
    if (!Files.isRegularFile(recipe)) {
      throw new UsageException(
          "No recipe at "
              + recipe.toAbsolutePath()
              + ". Pass -Precipe=<file.json>, or write that recipe.");
    }
    final Path assets = Inputs.assets(args);
    try {
      return style
          + ": wrote "
          + LeafWriter.write(style, JsonReader.object(recipe), assets)
          + " leaf pieces";
    } catch (final IllegalArgumentException e) {
      throw new UsageException(recipe + ": " + e.getMessage());
    }
  }
}
