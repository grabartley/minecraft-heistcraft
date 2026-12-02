package com.grahambartley.heistcraft.client.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ClientStatePathsTest {

  private static final Path CONFIG_DIR = Path.of("config");

  @Test
  @DisplayName("client state lives in the mod's own folder under the client config directory")
  void stateLivesUnderTheConfigDirectory() {
    assertEquals(
        CONFIG_DIR.resolve("heistcraft").resolve("client-state.json"),
        ClientStatePaths.in(CONFIG_DIR));
  }

  @Test
  @DisplayName("client state is not stored in a world save, so it belongs to the installation")
  void stateIsNotInsideAWorldSave() {
    final Path path = ClientStatePaths.in(CONFIG_DIR);

    assertTrue(path.startsWith(CONFIG_DIR));
    assertFalse(path.toString().contains("saves"));
  }

  @Test
  @DisplayName("two installations with different config directories keep separate state")
  void separateInstallationsKeepSeparateState() {
    assertNotEquals(ClientStatePaths.in(CONFIG_DIR), ClientStatePaths.in(Path.of("other-config")));
  }
}
