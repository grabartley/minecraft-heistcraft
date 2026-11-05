package com.grahambartley.moredoors.tools.doormodel.cli;

import java.nio.file.Path;

public final class ArtFolder {

  private ArtFolder() {}

  public static Path root() {
    return Path.of(System.getProperty("user.home"), "blockbench", "more_doors");
  }

  public static Path project(final String style) {
    return root().resolve(style).resolve(style + ".bbmodel");
  }

  public static Path preview(final String name) {
    return root().resolve("previews").resolve(name + ".bbmodel");
  }

  public static Path vanilla() {
    return root().resolve("vanilla").resolve("assets");
  }
}
