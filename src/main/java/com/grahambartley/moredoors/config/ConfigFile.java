package com.grahambartley.moredoors.config;

import com.grahambartley.moredoors.MoreDoors;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.Optional;

public final class ConfigFile {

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
      if (!json.equals(ConfigSerializer.toJson(config))) {
        MoreDoors.LOGGER.info(
            "Rewrote {} as the configuration the server actually adopted", configPath);
        save(paths, config);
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
    try {
      Files.createDirectories(configPath.getParent());
      Files.writeString(configPath, ConfigSerializer.toJson(config), StandardCharsets.UTF_8);
      return true;
    } catch (final IOException ex) {
      MoreDoors.LOGGER.error("Could not write {}", configPath, ex);
      return false;
    }
  }
}
