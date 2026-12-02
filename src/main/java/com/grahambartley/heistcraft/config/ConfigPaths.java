package com.grahambartley.heistcraft.config;

import com.grahambartley.heistcraft.HeistCraft;
import java.nio.file.Path;
import java.time.Instant;
import java.time.format.DateTimeFormatter;

public final class ConfigPaths {

  private static final String SERVER_CONFIG_FILE = "server-config.json";
  private static final String JSON_EXTENSION = ".json";
  private static final String BROKEN_INFIX = ".broken.";

  private final Path modDirectory;

  public ConfigPaths(final Path worldDirectory) {
    this.modDirectory = worldDirectory.resolve(HeistCraft.MOD_ID);
  }

  public Path getModDirectory() {
    return modDirectory;
  }

  public Path getServerConfigPath() {
    return modDirectory.resolve(SERVER_CONFIG_FILE);
  }

  public Path getBrokenBackupPath(final Path originalFile, final Instant when) {
    final String fileName = originalFile.getFileName().toString();
    final String baseName =
        fileName.endsWith(JSON_EXTENSION)
            ? fileName.substring(0, fileName.length() - JSON_EXTENSION.length())
            : fileName;
    final String timestamp = DateTimeFormatter.ISO_INSTANT.format(when).replace(":", "-");
    return originalFile.resolveSibling(baseName + BROKEN_INFIX + timestamp + JSON_EXTENSION);
  }
}
