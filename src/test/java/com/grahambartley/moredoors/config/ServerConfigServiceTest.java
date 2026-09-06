package com.grahambartley.moredoors.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ServerConfigServiceTest {

  private static final MoreDoorsConfig LOCKS_OFF =
      new MoreDoorsConfig(
          MultiBlockConfig.DEFAULT,
          SlidingDoorConfig.DEFAULT,
          new LockConfig(false, false),
          KnockingConfig.DEFAULT);

  @TempDir Path worldDirectory;

  private final List<MoreDoorsConfig> broadcasts = new ArrayList<>();

  private ConfigPaths paths;
  private ServerConfigService service;

  @BeforeEach
  void setUp() {
    paths = new ConfigPaths(worldDirectory);
    service = new ServerConfigService(paths, broadcasts::add);
  }

  @Test
  @DisplayName("a service that has not loaded yet answers with the defaults")
  void unloadedServiceAnswersWithDefaults() {
    assertEquals(MoreDoorsConfig.DEFAULT, service.get());
  }

  @Test
  @DisplayName("loading a world that has never been configured yields the defaults")
  void loadingFreshWorldYieldsDefaults() {
    service.load();

    assertEquals(MoreDoorsConfig.DEFAULT, service.get());
    assertTrue(Files.exists(paths.getServerConfigPath()));
  }

  @Test
  @DisplayName("loading picks up what a previous run saved, so a restart is not a reset")
  void loadingPicksUpTheSavedConfig() {
    ConfigFile.save(paths, LOCKS_OFF);

    service.load();

    assertEquals(LOCKS_OFF, service.get());
  }

  @Test
  @DisplayName("an update becomes the current config and is written to the world save")
  void updateBecomesCurrentAndPersists() {
    service.load();

    assertTrue(service.update(LOCKS_OFF));

    assertEquals(LOCKS_OFF, service.get());
    assertEquals(LOCKS_OFF, ConfigFile.load(paths, Instant.EPOCH));
  }

  @Test
  @DisplayName("an update is announced once so connected clients can be told")
  void updateIsAnnouncedOnce() {
    service.load();

    service.update(LOCKS_OFF);

    assertEquals(List.of(LOCKS_OFF), broadcasts);
  }

  @Test
  @DisplayName("setting a value to what it already is announces nothing")
  void unchangedUpdateAnnouncesNothing() {
    service.load();

    assertTrue(service.update(MoreDoorsConfig.DEFAULT));

    assertEquals(List.of(), broadcasts);
  }

  @Test
  @DisplayName("a null update is refused and leaves the current config alone")
  void nullUpdateIsRefused() {
    service.load();

    assertFalse(service.update(null));

    assertEquals(MoreDoorsConfig.DEFAULT, service.get());
    assertEquals(List.of(), broadcasts);
  }

  @Test
  @DisplayName("an out-of-range value reaches disk and clients already clamped")
  void outOfRangeUpdateIsClamped() {
    service.load();

    service.update(
        new MoreDoorsConfig(
            new MultiBlockConfig(99, 0, true),
            SlidingDoorConfig.DEFAULT,
            LockConfig.DEFAULT,
            KnockingConfig.DEFAULT));

    final MultiBlockConfig stored = ConfigFile.load(paths, Instant.EPOCH).multiBlock();
    assertEquals(MultiBlockConfig.MAX_DOOR_HEIGHT, stored.maxDoorHeight());
    assertEquals(MultiBlockConfig.MIN_DOOR_WIDTH, stored.maxDoorWidth());
    assertEquals(List.of(service.get()), broadcasts);
  }

  @Test
  @DisplayName("an update that cannot be written is not adopted, so disk and memory agree")
  void unwritableUpdateIsNotAdopted() throws IOException {
    service.load();
    Files.delete(paths.getServerConfigPath());
    Files.createDirectory(paths.getServerConfigPath());

    assertFalse(service.update(LOCKS_OFF));

    assertEquals(MoreDoorsConfig.DEFAULT, service.get());
    assertEquals(List.of(), broadcasts);
  }
}
