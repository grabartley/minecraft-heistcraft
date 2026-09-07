package com.grahambartley.moredoors.config;

import com.grahambartley.moredoors.MoreDoors;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.Optional;

public final class ConfigFile {

  private static final String PENDING_SUFFIX = ".pending";

  private ConfigFile() {}

  public static MoreDoorsConfig load(final ConfigPaths paths, final Instant when) {
    final Path configPath = paths.getServerConfigPath();
    if (!Files.exists(configPath)) {
      save(paths, MoreDoorsConfig.DEFAULT);
      return MoreDoorsConfig.DEFAULT;
    }

    final String json;
    try {
      json = Files.readString(configPath, StandardCharsets.UTF_8);
    } catch (final IOException ex) {
      MoreDoors.LOGGER.error(
          "Could not read {}, falling back to default configuration", configPath, ex);
      return MoreDoorsConfig.DEFAULT;
    }

    final Optional<MoreDoorsConfig> parsed = ConfigSerializer.fromJson(json);
    if (parsed.isPresent()) {
      final MoreDoorsConfig config = parsed.get();
      if (!json.equals(ConfigSerializer.toJson(config)) && save(paths, config)) {
        MoreDoors.LOGGER.info("Normalised {} to the configuration the server adopted", configPath);
      }
      return config;
    }

    final Path backupPath = paths.getBrokenBackupPath(configPath, when);
    try {
      Files.move(configPath, backupPath, StandardCopyOption.REPLACE_EXISTING);
      MoreDoors.LOGGER.error(
          "Could not parse {}, preserved it as {} and fell back to default configuration",
          configPath,
          backupPath);
    } catch (final IOException ex) {
      MoreDoors.LOGGER.error(
          "Could not parse {} and could not preserve it as {}, falling back to default"
              + " configuration",
          configPath,
          backupPath,
          ex);
      return MoreDoorsConfig.DEFAULT;
    }

    save(paths, MoreDoorsConfig.DEFAULT);
    return MoreDoorsConfig.DEFAULT;
  }

  public static boolean save(final ConfigPaths paths, final MoreDoorsConfig config) {
    final Path configPath = paths.getServerConfigPath();
    final Path pendingPath = configPath.resolveSibling(configPath.getFileName() + PENDING_SUFFIX);
    try {
      Files.createDirectories(configPath.getParent());
      Files.writeString(pendingPath, ConfigSerializer.toJson(config), StandardCharsets.UTF_8);
      moveIntoPlace(pendingPath, configPath);
      return true;
    } catch (final IOException ex) {
      MoreDoors.LOGGER.error("Could not write {}", configPath, ex);
      discard(pendingPath);
      return false;
    }
  }

  private static void discard(final Path pendingPath) {
    try {
      Files.deleteIfExists(pendingPath);
    } catch (final IOException ex) {
      MoreDoors.LOGGER.warn("Could not clean up {}", pendingPath, ex);
    }
  }

  private static void moveIntoPlace(final Path pendingPath, final Path configPath)
      throws IOException {
    try {
      Files.move(
          pendingPath,
          configPath,
          StandardCopyOption.REPLACE_EXISTING,
          StandardCopyOption.ATOMIC_MOVE);
    } catch (final AtomicMoveNotSupportedException ex) {
      Files.move(pendingPath, configPath, StandardCopyOption.REPLACE_EXISTING);
    }
  }
}
