package com.grahambartley.moredoors.command;

import com.grahambartley.moredoors.config.ServerConfigService;
import net.minecraft.server.command.ServerCommandSource;

public final class OperatorGate {

  private OperatorGate() {}

  public static boolean allows(final ServerCommandSource source) {
    return source.hasPermissionLevel(ServerConfigService.OP_PERMISSION_LEVEL);
  }
}
