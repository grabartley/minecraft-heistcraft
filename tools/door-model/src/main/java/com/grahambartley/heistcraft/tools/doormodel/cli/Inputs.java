package com.grahambartley.heistcraft.tools.doormodel.cli;

import com.grahambartley.heistcraft.tools.doormodel.ArtFolder;
import com.grahambartley.heistcraft.tools.doormodel.slice.Project;
import java.nio.file.Files;
import java.nio.file.Path;

final class Inputs {

  static final String SHIPPED_ASSETS = "src/main/resources/assets/heistcraft";
  static final String DOOR_EXAMPLE = "barn_door";
  static final String SLICED_DOOR_EXAMPLE = "vault_door";
  static final String HATCH_EXAMPLE = "oak_hatch";
  static final String SLICED_HATCH_EXAMPLE = "vault_hatch";
  static final String RECIPES = "tools/door-model/recipes";
  static final String PANEL_DOOR_EXAMPLE = "shoji_door";

  private Inputs() {}

  static Path assets(final Args args) {
    final Path assets = Path.of(args.optional("assets", SHIPPED_ASSETS));
    if (!Files.isDirectory(assets)) {
      throw new UsageException(
          "No assets folder at "
              + assets.toAbsolutePath()
              + ". Pass -Passets=<folder>, or run the task from the repo.");
    }
    return assets;
  }

  static Path recipe(final Args args, final String style) {
    return Path.of(args.optional("recipe", RECIPES + "/" + style + ".json"));
  }

  static Project project(final Args args, final String style) {
    final Path project = Path.of(args.optional("project", ArtFolder.project(style).toString()));
    if (!Files.isRegularFile(project)) {
      throw new UsageException(
          "No project at "
              + project.toAbsolutePath()
              + ". Pass -Pproject=<file.bbmodel>, or create that project.");
    }
    return Project.load(project);
  }

  static void source(final String style, final Path file) {
    if (!Files.isRegularFile(file)) {
      throw new UsageException(
          style + " is sliced from " + file.toAbsolutePath() + ", which is missing.");
    }
  }

  static Path vanilla() {
    final Path vanilla = ArtFolder.vanilla();
    if (!Files.isDirectory(vanilla)) {
      throw new UsageException(
          "No vanilla textures at "
              + vanilla
              + ". Run ./gradlew :tools:door-model:setupDoorArt first.");
    }
    return vanilla;
  }
}
