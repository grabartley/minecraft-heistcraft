package com.grahambartley.heistcraft.client.gui.config;

import com.grahambartley.heistcraft.command.OperatorGate;
import com.grahambartley.heistcraft.network.ConfigEditPayload;
import java.util.Optional;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;

public enum ServerConfigAccess {
  EDITABLE(true, true, null),
  NOT_OPERATOR(false, true, "heistcraft.config.access.not_operator"),
  NOT_IN_WORLD(false, false, "heistcraft.config.access.not_in_world");

  private final boolean editable;
  private final boolean showsServer;
  private final String messageKey;

  ServerConfigAccess(final boolean editable, final boolean showsServer, final String messageKey) {
    this.editable = editable;
    this.showsServer = showsServer;
    this.messageKey = messageKey;
  }

  public boolean editable() {
    return editable;
  }

  public boolean showsServer() {
    return showsServer;
  }

  public Optional<String> messageKey() {
    return Optional.ofNullable(messageKey);
  }

  public static ServerConfigAccess of(final boolean inWorld, final boolean operator) {
    if (!inWorld) {
      return NOT_IN_WORLD;
    }
    return operator ? EDITABLE : NOT_OPERATOR;
  }

  public static ServerConfigAccess of(final MinecraftClient client) {
    if (client == null
        || client.player == null
        || !ClientPlayNetworking.canSend(ConfigEditPayload.ID)) {
      return NOT_IN_WORLD;
    }
    return of(true, client.player.hasPermissionLevel(OperatorGate.OP_PERMISSION_LEVEL));
  }
}
