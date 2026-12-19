package com.grahambartley.heistcraft.tools.structures.world;

import static com.grahambartley.heistcraft.tools.structures.template.BlockState.NAMESPACE;

public record RoomSocket(String vault, String socket) {

  public static final String FOLDER = "vault_rooms/";

  public String pool() {
    return NAMESPACE + FOLDER + vault + "/" + socket;
  }

  public String path(final String variant) {
    return FOLDER + vault + "/" + socket + "/" + variant;
  }
}
