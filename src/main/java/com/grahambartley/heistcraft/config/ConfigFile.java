package com.grahambartley.heistcraft.config;

import com.grahambartley.heistcraft.HeistCraft;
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

  public static HeistCraftConfig load(final ConfigPaths paths, final Instant when) {
    final Path configPath = paths.getServerConfigPath();
    if (!Files.exists(configPath)) {
      save(paths, HeistCraftConfig.DEFAULT);
      return HeistCraftConfig.DEFAULT;
    }

    final String json;
    try {
      json = Files.readString(configPath, StandardCharsets.UTF_8);
    } catch (final IOException ex) {
      HeistCraft.LOGGER.error(
          "Could not read {}, falling back to default configuration", configPath, ex);
      return HeistCraftConfig.DEFAULT;
    }

    final Optional<HeistCraftConfig> parsed = ConfigSerializer.fromJson(json);
    if (parsed.isPresent()) {
      final HeistCraftConfig config = parsed.get();
      if (!json.equals(ConfigSerializer.toJson(config)) && save(paths, config)) {
        HeistCraft.LOGGER.info("Normalised {} to the configuration the server adopted", configPath);
      }
      return config;
    }

    final Path backupPath = paths.getBrokenBackupPath(configPath, when);
    try {
      Files.move(configPath, backupPath, StandardCopyOption.REPLACE_EXISTING);
      HeistCraft.LOGGER.error(
          "Could not parse {}, preserved it as {} and fell back to default configuration",
          configPath,
          backupPath);
    } catch (final IOException ex) {
      HeistCraft.LOGGER.error(
          "Could not parse {} and could not preserve it as {}, falling back to default"
              + " configuration",
          configPath,
          backupPath,
          ex);
      return HeistCraftConfig.DEFAULT;
    }

    save(paths, HeistCraftConfig.DEFAULT);
    return HeistCraftConfig.DEFAULT;
  }

  public static boolean save(final ConfigPaths paths, final HeistCraftConfig config) {
    final Path configPath = paths.getServerConfigPath();
    final Path pendingPath = configPath.resolveSibling(configPath.getFileName() + PENDING_SUFFIX);
    try {
      Files.createDirectories(configPath.getParent());
      Files.writeString(pendingPath, ConfigSerializer.toJson(config), StandardCharsets.UTF_8);
      moveIntoPlace(pendingPath, configPath);
      return true;
    } catch (final IOException ex) {
      HeistCraft.LOGGER.error("Could not write {}", configPath, ex);
      discard(pendingPath);
      return false;
    }
  }

  private static void discard(final Path pendingPath) {
    try {
      Files.deleteIfExists(pendingPath);
    } catch (final IOException ex) {
      HeistCraft.LOGGER.warn("Could not clean up {}", pendingPath, ex);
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
