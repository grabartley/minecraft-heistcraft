package com.grahambartley.moredoors.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ServerConfigHolderTest {

  @TempDir Path worldDirectory;

  private ServerConfigService service;

  @BeforeEach
  void setUp() {
    ServerConfigHolder.clear();
    service = new ServerConfigService(new ConfigPaths(worldDirectory), config -> {});
  }

  @AfterEach
  void tearDown() {
    ServerConfigHolder.clear();
  }

  @Test
  @DisplayName("with no server running the holder answers with the defaults rather than nothing")
  void noServerAnswersWithDefaults() {
    assertEquals(MoreDoorsConfig.DEFAULT, ServerConfigHolder.current());
    assertEquals(Optional.empty(), ServerConfigHolder.service());
  }

  @Test
  @DisplayName("an installed service is what callers read the live config from")
  void installedServiceIsRead() {
    service.load();
    service.update(ConfigFixtures.SLIDING_OFF);

    ServerConfigHolder.install(service);

    assertSame(service, ServerConfigHolder.service().orElseThrow());
    assertEquals(service.get(), ServerConfigHolder.current());
  }

  @Test
  @DisplayName("a later change through the service is visible to everyone reading the holder")
  void laterChangesAreVisible() {
    service.load();
    ServerConfigHolder.install(service);

    final MoreDoorsConfig updated =
        new MoreDoorsConfig(
            MultiBlockConfig.DEFAULT,
            SlidingDoorConfig.DEFAULT,
            LockConfig.DEFAULT,
            new KnockingConfig(
                KnockConfig.DEFAULT.withEnabled(false), DoorbellConfig.DEFAULT.withEnabled(false)),
            AdvancementConfig.DEFAULT,
            LootConfig.DEFAULT);
    assertTrue(service.update(updated));

    assertEquals(updated, ServerConfigHolder.current());
  }

  @Test
  @DisplayName("a stopped server leaves no stale config behind for the next one")
  void stoppedServerLeavesNothingStale() {
    service.load();
    service.update(
        new MoreDoorsConfig(
            new MultiBlockConfig(
                MultiBlockConfig.DEFAULT_MIN_DOOR_HEIGHT,
                2,
                MultiBlockConfig.DEFAULT_MIN_DOOR_WIDTH,
                1,
                false),
            SlidingDoorConfig.DEFAULT,
            LockConfig.DEFAULT,
            KnockingConfig.DEFAULT,
            AdvancementConfig.DEFAULT,
            LootConfig.DEFAULT));
    ServerConfigHolder.install(service);

    ServerConfigHolder.clear();

    assertEquals(MoreDoorsConfig.DEFAULT, ServerConfigHolder.current());
    assertEquals(Optional.empty(), ServerConfigHolder.service());
  }

  @Test
  @DisplayName("opening a second world replaces the first world's service")
  void secondWorldReplacesTheFirst() {
    final ServerConfigService other =
        new ServerConfigService(new ConfigPaths(worldDirectory.resolve("other")), config -> {});
    ServerConfigHolder.install(service);

    ServerConfigHolder.install(other);

    assertSame(other, ServerConfigHolder.service().orElseThrow());
  }
}
