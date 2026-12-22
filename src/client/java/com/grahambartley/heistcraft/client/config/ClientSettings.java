package com.grahambartley.heistcraft.client.config;

import com.grahambartley.shared.gore.client.api.GoreLevel;
import java.util.function.UnaryOperator;

public record ClientSettings(ClientState state, GoreLevel goreLevel) {

  public static final GoreLevel DEFAULT_GORE_LEVEL = GoreLevel.FULL;

  public static final ClientSettings DEFAULT =
      new ClientSettings(ClientState.DEFAULT, DEFAULT_GORE_LEVEL);

  public ClientSettings withState(final UnaryOperator<ClientState> change) {
    return new ClientSettings(change.apply(state), goreLevel);
  }

  public ClientSettings withGoreLevel(final GoreLevel level) {
    return new ClientSettings(state, level);
  }
}
