package com.grahambartley.heistcraft.client.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ClientStateFileTest {

  @TempDir Path configDirectory;

  private Path statePath() {
    return ClientStatePaths.in(configDirectory);
  }

  private void writeState(final String json) throws IOException {
    Files.createDirectories(statePath().getParent());
    Files.writeString(statePath(), json, StandardCharsets.UTF_8);
  }

  @Test
  @DisplayName("a fresh installation loads the defaults")
  void missingFileLoadsDefaults() {
    assertEquals(ClientState.DEFAULT, ClientStateFile.load(statePath()));
  }

  @Test
  @DisplayName("loading writes nothing, so state only reaches disk when it actually changes")
  void loadingDoesNotCreateAFile() {
    ClientStateFile.load(statePath());

    assertFalse(Files.exists(statePath()));
  }

  @Test
  @DisplayName("saved state survives being written and loaded again, as it must across a restart")
  void savedStateSurvivesRestart() {
    final ClientState state = ClientState.DEFAULT.withConfigScreenHintShown(true);

    assertTrue(ClientStateFile.save(statePath(), state));

    assertEquals(state, ClientStateFile.load(statePath()));
  }

  @Test
  @DisplayName("saving creates the mod's config folder when the installation has never held one")
  void saveCreatesTheModDirectory() {
    assertTrue(ClientStateFile.save(statePath(), ClientState.DEFAULT));

    assertTrue(Files.isDirectory(statePath().getParent()));
  }

  @Test
  @DisplayName("a corrupted file falls back to defaults instead of crashing the client")
  void corruptedFileLoadsDefaults() throws IOException {
    writeState("{ this is not json");

    assertEquals(ClientState.DEFAULT, ClientStateFile.load(statePath()));
  }

  @Test
  @DisplayName("an empty file falls back to defaults instead of crashing the client")
  void emptyFileLoadsDefaults() throws IOException {
    writeState("");

    assertEquals(ClientState.DEFAULT, ClientStateFile.load(statePath()));
  }

  @Test
  @DisplayName("a corrupted file is replaced the next time state is saved")
  void corruptedFileIsReplacedOnSave() throws IOException {
    writeState("{ this is not json");

    ClientStateFile.save(statePath(), ClientState.DEFAULT.withConfigScreenHintShown(true));

    assertEquals(
        ClientState.DEFAULT.withConfigScreenHintShown(true), ClientStateFile.load(statePath()));
  }

  @Test
  @DisplayName("saving leaves no temporary file behind, so the folder holds only the state file")
  void savingLeavesNoTemporaryFile() throws IOException {
    ClientStateFile.save(statePath(), ClientState.DEFAULT);

    try (var files = Files.list(statePath().getParent())) {
      final List<String> names = files.map(path -> path.getFileName().toString()).toList();
      assertEquals(List.of("client-state.json"), names);
    }
  }

  @Test
  @DisplayName("saving twice replaces the file rather than accumulating copies")
  void savingTwiceReplacesTheFile() throws IOException {
    ClientStateFile.save(statePath(), ClientState.DEFAULT);
    ClientStateFile.save(statePath(), ClientState.DEFAULT.withConfigScreenHintShown(true));

    try (var files = Files.list(statePath().getParent())) {
      assertEquals(1, files.count());
    }
    assertTrue(ClientStateFile.load(statePath()).configScreenHintShown());
  }
}
