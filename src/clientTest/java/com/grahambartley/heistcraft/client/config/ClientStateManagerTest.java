package com.grahambartley.heistcraft.client.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ClientStateManagerTest {

  @TempDir Path configDirectory;

  private Path statePath() {
    return ClientStatePaths.in(configDirectory);
  }

  private ClientStateManager manager() {
    return new ClientStateManager(statePath());
  }

  @Test
  @DisplayName("state reads as the defaults before anything is loaded")
  void defaultsBeforeLoading() {
    assertEquals(ClientState.DEFAULT, manager().get());
  }

  @Test
  @DisplayName("loading a fresh installation leaves the defaults in place")
  void loadingAFreshInstallation() {
    final ClientStateManager manager = manager();

    manager.load();

    assertEquals(ClientState.DEFAULT, manager.get());
  }

  @Test
  @DisplayName("a change is written out and is what the next launch loads")
  void changesReachTheNextLaunch() {
    final ClientStateManager manager = manager();

    assertTrue(manager.update(state -> state.withConfigScreenHintShown(true)));

    final ClientStateManager nextLaunch = manager();
    nextLaunch.load();
    assertTrue(nextLaunch.get().configScreenHintShown());
  }

  @Test
  @DisplayName("a change is visible immediately without reloading from disk")
  void changeIsVisibleImmediately() {
    final ClientStateManager manager = manager();

    manager.update(state -> state.withConfigScreenHintShown(true));

    assertTrue(manager.get().configScreenHintShown());
  }

  @Test
  @DisplayName("an update that changes nothing writes no file, so idle play does no disk work")
  void unchangedUpdateWritesNothing() {
    final ClientStateManager manager = manager();

    assertTrue(manager.update(state -> state));

    assertFalse(Files.exists(statePath()));
  }

  @Test
  @DisplayName("an update that repeats the current value writes no file")
  void repeatedValueWritesNothing() throws IOException {
    final ClientStateManager manager = manager();
    manager.update(state -> state.withConfigScreenHintShown(true));
    final String afterFirstWrite = Files.readString(statePath(), StandardCharsets.UTF_8);
    Files.writeString(statePath(), "{ deliberately corrupted", StandardCharsets.UTF_8);

    manager.update(state -> state.withConfigScreenHintShown(true));

    assertEquals("{ deliberately corrupted", Files.readString(statePath(), StandardCharsets.UTF_8));
    assertFalse(afterFirstWrite.isEmpty());
  }

  @Test
  @DisplayName("a corrupted file loads as defaults, and the next change overwrites it")
  void corruptedFileRecoversOnNextChange() throws IOException {
    Files.createDirectories(statePath().getParent());
    Files.writeString(statePath(), "{ this is not json", StandardCharsets.UTF_8);
    final ClientStateManager manager = manager();

    manager.load();
    assertEquals(ClientState.DEFAULT, manager.get());

    manager.update(state -> state.withConfigScreenHintShown(true));

    final ClientStateManager nextLaunch = manager();
    nextLaunch.load();
    assertTrue(nextLaunch.get().configScreenHintShown());
  }
}
