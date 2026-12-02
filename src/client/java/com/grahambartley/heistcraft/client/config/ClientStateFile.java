package com.grahambartley.heistcraft.client.config;

import com.grahambartley.heistcraft.HeistCraft;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;

public final class ClientStateFile {

  private static final String TEMP_SUFFIX = ".tmp";

  private ClientStateFile() {}

  public static ClientState load(final Path path) {
    if (!Files.exists(path)) {
      return ClientState.DEFAULT;
    }

    final String json;
    try {
      json = Files.readString(path, StandardCharsets.UTF_8);
    } catch (final IOException ex) {
      HeistCraft.LOGGER.warn("Could not read {}, falling back to default client state", path, ex);
      return ClientState.DEFAULT;
    }

    final Optional<ClientState> parsed = ClientStateSerializer.fromJson(json);
    if (parsed.isEmpty()) {
      HeistCraft.LOGGER.warn("Could not parse {}, falling back to default client state", path);
      return ClientState.DEFAULT;
    }
    return parsed.get();
  }

  public static boolean save(final Path path, final ClientState state) {
    final Path tempPath = path.resolveSibling(path.getFileName().toString() + TEMP_SUFFIX);
    try {
      Files.createDirectories(path.getParent());
      Files.writeString(tempPath, ClientStateSerializer.toJson(state), StandardCharsets.UTF_8);
      moveIntoPlace(tempPath, path);
      return true;
    } catch (final IOException ex) {
      HeistCraft.LOGGER.error("Could not write {}", path, ex);
      return false;
    }
  }

  private static void moveIntoPlace(final Path tempPath, final Path path) throws IOException {
    try {
      Files.move(
          tempPath, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    } catch (final AtomicMoveNotSupportedException ex) {
      Files.move(tempPath, path, StandardCopyOption.REPLACE_EXISTING);
    }
  }
}
