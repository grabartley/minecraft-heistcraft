package com.grahambartley.moredoors.client.config;

public record ClientState(boolean configScreenHintShown) {

  public static final boolean DEFAULT_CONFIG_SCREEN_HINT_SHOWN = false;

  public static final ClientState DEFAULT = new ClientState(DEFAULT_CONFIG_SCREEN_HINT_SHOWN);

  public ClientState withConfigScreenHintShown(final boolean shown) {
    return new ClientState(shown);
  }
}
