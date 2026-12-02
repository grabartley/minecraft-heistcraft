package com.grahambartley.heistcraft.command;

import net.minecraft.server.command.ServerCommandSource;

public final class OperatorGate {

  public static final int OP_PERMISSION_LEVEL = 2;

  private OperatorGate() {}

  public static boolean allows(final ServerCommandSource source) {
    return source.hasPermissionLevel(OP_PERMISSION_LEVEL);
  }
}
