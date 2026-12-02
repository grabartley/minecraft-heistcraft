package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigFileTest {

  private static final Instant WHEN = Instant.parse("2026-08-22T20:13:59Z");

  @TempDir Path worldDirectory;

  private ConfigPaths paths() {
    return new ConfigPaths(worldDirectory);
  }

  private void writeConfig(final String json) throws IOException {
    final Path configPath = paths().getServerConfigPath();
    Files.createDirectories(configPath.getParent());
    Files.writeString(configPath, json, StandardCharsets.UTF_8);
  }

  @Test
  @DisplayName(
      "a file the server had to correct is written back, so the owner can see what it runs")
  void aCorrectedFileIsWrittenBack() throws IOException {
    writeConfig("{\"multiBlock\":{\"minDoorHeight\":5,\"maxDoorHeight\":3}}");

    final HeistCraftConfig loaded = ConfigFile.load(paths(), WHEN);

    assertEquals(3, loaded.multiBlock().minDoorHeight());
    final String corrected = Files.readString(paths().getServerConfigPath());
    assertTrue(
        corrected.contains("\"minDoorHeight\": 3"),
        "The corrected bound should be visible in the file");

    assertEquals(loaded, ConfigFile.load(paths(), WHEN));
    assertEquals(
        corrected,
        Files.readString(paths().getServerConfigPath()),
        "The corrected file should already be settled, so a second load changes nothing");
  }

  @Test
  @DisplayName("a file that already says what the server runs is not touched at all")
  void anUnchangedFileIsNotRewritten() throws IOException {
    ConfigFile.load(paths(), WHEN);
    final Path configPath = paths().getServerConfigPath();
    final FileTime writtenAt = FileTime.fromMillis(0L);
    Files.setLastModifiedTime(configPath, writtenAt);

    ConfigFile.load(paths(), WHEN);

    assertEquals(writtenAt, Files.getLastModifiedTime(configPath));
  }

  @Test
  @DisplayName("a world with no config file gets the defaults written out for it")
  void missingFileWritesDefaults() {
    assertEquals(HeistCraftConfig.DEFAULT, ConfigFile.load(paths(), WHEN));

    assertTrue(Files.exists(paths().getServerConfigPath()));
  }

  @Test
  @DisplayName("the file written for a new world reloads as the defaults")
  void writtenDefaultsReload() {
    ConfigFile.load(paths(), WHEN);

    assertEquals(HeistCraftConfig.DEFAULT, ConfigFile.load(paths(), WHEN));
  }

  @Test
  @DisplayName(
      "a saved config survives being written and loaded again, as it must across a restart")
  void savedConfigSurvivesReload() {
    final HeistCraftConfig config =
        HeistCraftConfig.DEFAULT
            .withMultiBlock(
                new MultiBlockConfig(
                    MultiBlockConfig.DEFAULT_MIN_DOOR_HEIGHT,
                    3,
                    MultiBlockConfig.DEFAULT_MIN_DOOR_WIDTH,
                    2,
                    false))
            .withSlidingDoors(new SlidingDoorConfig(false, new AutomaticDoorConfig(false, 7)))
            .withLocks(
                new LockConfig(
                    false,
                    true,
                    9,
                    false,
                    new PickingConfig(new PickDurations(11, 22, 33, 44), true)))
            .withKnocking(
                new KnockingConfig(
                    KnockConfig.DEFAULT.withEnabled(true),
                    DoorbellConfig.DEFAULT.withEnabled(false)));

    assertTrue(ConfigFile.save(paths(), config));

    assertEquals(config, ConfigFile.load(paths(), WHEN));
  }

  @Test
  @DisplayName("a hand-edited file with only some options set loads the rest as defaults")
  void partialFileLoadsWithDefaults() throws IOException {
    writeConfig("{\"locks\":{\"lockpickingEnabled\":false}}");

    final HeistCraftConfig config = ConfigFile.load(paths(), WHEN);

    assertFalse(config.locks().lockpickingEnabled());
    assertTrue(config.locks().locksEnabled());
    assertEquals(MultiBlockConfig.DEFAULT, config.multiBlock());
  }

  @Test
  @DisplayName("a corrupted file yields defaults instead of stopping the world loading")
  void corruptedFileYieldsDefaults() throws IOException {
    writeConfig("{ this is not json");

    assertEquals(HeistCraftConfig.DEFAULT, ConfigFile.load(paths(), WHEN));
  }

  @Test
  @DisplayName("a corrupted file is preserved rather than overwritten, so the edit is not lost")
  void corruptedFileIsPreserved() throws IOException {
    writeConfig("{ this is not json");

    ConfigFile.load(paths(), WHEN);

    final Path backup = paths().getBrokenBackupPath(paths().getServerConfigPath(), WHEN);
    assertTrue(Files.exists(backup));
    assertEquals("{ this is not json", Files.readString(backup, StandardCharsets.UTF_8));
  }

  @Test
  @DisplayName("the defaults are written back after a corrupted file is set aside")
  void defaultsReplaceACorruptedFile() throws IOException {
    writeConfig("{ this is not json");

    ConfigFile.load(paths(), WHEN);

    assertEquals(HeistCraftConfig.DEFAULT, ConfigFile.load(paths(), WHEN));
  }

  @Test
  @DisplayName("an empty config file is treated as corrupted rather than as an empty config")
  void emptyFileIsPreserved() throws IOException {
    writeConfig("");

    assertEquals(HeistCraftConfig.DEFAULT, ConfigFile.load(paths(), WHEN));
    assertTrue(Files.exists(paths().getBrokenBackupPath(paths().getServerConfigPath(), WHEN)));
  }

  @Test
  @DisplayName("two worlds hold independent configuration")
  void twoWorldsAreIndependent() throws IOException {
    final Path otherWorld = worldDirectory.resolve("other");
    final ConfigPaths otherPaths = new ConfigPaths(otherWorld);
    writeConfig("{\"locks\":{\"locksEnabled\":false}}");

    final HeistCraftConfig thisWorld = ConfigFile.load(paths(), WHEN);
    final HeistCraftConfig thatWorld = ConfigFile.load(otherPaths, WHEN);

    assertFalse(thisWorld.locks().locksEnabled());
    assertTrue(thatWorld.locks().locksEnabled());
  }

  @Test
  @DisplayName("saving creates the mod directory when a world has never held one")
  void saveCreatesTheModDirectory() {
    assertTrue(ConfigFile.save(paths(), HeistCraftConfig.DEFAULT));

    assertTrue(Files.isDirectory(paths().getModDirectory()));
  }

  @Test
  @DisplayName("a second corruption at a later time preserves both broken files")
  void repeatedCorruptionKeepsEveryBrokenFile() throws IOException {
    writeConfig("{ first corruption");
    ConfigFile.load(paths(), WHEN);

    writeConfig("{ second corruption");
    ConfigFile.load(paths(), WHEN.plusSeconds(60));

    try (var files = Files.list(paths().getModDirectory())) {
      final List<String> names = files.map(path -> path.getFileName().toString()).sorted().toList();
      assertEquals(3, names.size());
    }
  }
}
