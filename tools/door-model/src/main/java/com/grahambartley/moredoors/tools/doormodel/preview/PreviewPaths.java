package com.grahambartley.moredoors.tools.doormodel.preview;

import java.nio.file.Path;

public final class PreviewPaths {

  public static final Path DEFAULT_VANILLA =
      Path.of(System.getProperty("user.home"), "blockbench", "more_doors", "vanilla", "assets");

  private PreviewPaths() {}

  public static Path defaultOut(final String name) {
    return Path.of(
        System.getProperty("user.home"), "blockbench", "more_doors", "previews", name + ".bbmodel");
  }
}
