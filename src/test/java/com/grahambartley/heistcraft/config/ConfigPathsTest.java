package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.nio.file.Path;
import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ConfigPathsTest {

  private static final Path WORLD = Path.of("saves", "New World");
  private static final Instant WHEN = Instant.parse("2026-08-22T20:13:59Z");

  private final ConfigPaths paths = new ConfigPaths(WORLD);

  @Test
  @DisplayName("the mod keeps its files in its own directory inside the world save")
  void modDirectoryIsInsideTheWorld() {
    assertEquals(WORLD.resolve("heistcraft"), paths.getModDirectory());
  }

  @Test
  @DisplayName("the server config lives in that directory, so it travels with the world")
  void serverConfigIsInTheModDirectory() {
    assertEquals(
        WORLD.resolve("heistcraft").resolve("server-config.json"), paths.getServerConfigPath());
  }

  @Test
  @DisplayName("two worlds resolve to different config files")
  void twoWorldsDoNotShareAConfigFile() {
    final ConfigPaths other = new ConfigPaths(Path.of("saves", "Another World"));

    assertNotEquals(paths.getServerConfigPath(), other.getServerConfigPath());
  }

  @Test
  @DisplayName("a broken config is preserved beside the original with a timestamp in its name")
  void brokenBackupSitsBesideTheOriginal() {
    final Path backup = paths.getBrokenBackupPath(paths.getServerConfigPath(), WHEN);

    assertEquals(paths.getModDirectory(), backup.getParent());
    assertEquals("server-config.broken.2026-08-22T20-13-59Z.json", backup.getFileName().toString());
  }

  @Test
  @DisplayName("the backup name carries no colons, which Windows will not accept in a file name")
  void backupNameIsSafeOnWindows() {
    final String name =
        paths.getBrokenBackupPath(paths.getServerConfigPath(), WHEN).getFileName().toString();

    assertFalse(name.contains(":"));
  }

  @Test
  @DisplayName("two failures at different times preserve two separate files")
  void repeatedFailuresDoNotOverwriteEachOther() {
    final Path first = paths.getBrokenBackupPath(paths.getServerConfigPath(), WHEN);
    final Path second =
        paths.getBrokenBackupPath(paths.getServerConfigPath(), WHEN.plusSeconds(60));

    assertNotEquals(first, second);
  }

  @Test
  @DisplayName("a file without a json extension still gets a usable backup name")
  void backupOfAnExtensionlessFile() {
    final Path backup =
        paths.getBrokenBackupPath(paths.getModDirectory().resolve("server-config"), WHEN);

    assertEquals("server-config.broken.2026-08-22T20-13-59Z.json", backup.getFileName().toString());
  }
}
