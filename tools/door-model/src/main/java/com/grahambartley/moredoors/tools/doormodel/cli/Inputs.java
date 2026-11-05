package com.grahambartley.moredoors.tools.doormodel.cli;

import com.grahambartley.moredoors.tools.doormodel.ArtFolder;
import com.grahambartley.moredoors.tools.doormodel.slice.Project;
import java.nio.file.Files;
import java.nio.file.Path;

final class Inputs {

  static final String SHIPPED_ASSETS = "src/main/resources/assets/more-doors";
  static final String DOOR_EXAMPLE = "barn_door";
  static final String HATCH_EXAMPLE = "oak_hatch";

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

  static Project project(final Args args, final String style) {
    final Path project = Path.of(args.optional("project", ArtFolder.project(style).toString()));
    if (!Files.isRegularFile(project)) {
      throw new UsageException(
          "No project at " + project + ". Pass -Pproject=<file.bbmodel>, or create that project.");
    }
    return Project.load(project);
  }

  static void source(final String style, final Path file) {
    if (!Files.isRegularFile(file)) {
      throw new UsageException(style + " is sliced from " + file + ", which is missing.");
    }
  }
}
