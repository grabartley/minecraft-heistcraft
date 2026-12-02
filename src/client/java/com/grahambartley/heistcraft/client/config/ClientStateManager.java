package com.grahambartley.heistcraft.client.config;

import java.nio.file.Path;
import java.util.function.UnaryOperator;

public final class ClientStateManager {

  private final Path path;

  private ClientState state = ClientState.DEFAULT;

  public ClientStateManager(final Path path) {
    this.path = path;
  }

  public ClientState get() {
    return state;
  }

  public void load() {
    state = ClientStateFile.load(path);
  }

  public boolean update(final UnaryOperator<ClientState> change) {
    final ClientState updated = change.apply(state);
    if (updated.equals(state)) {
      return true;
    }
    state = updated;
    return ClientStateFile.save(path, updated);
  }
}
