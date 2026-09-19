package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.network.PickProgressPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;

public final class PuzzleProgress {

  private PuzzleProgress() {}

  public static void report(
      final ServerPlayerEntity player, final int pinsSet, final PinOutcome outcome) {
    if (ServerPlayNetworking.canSend(player, PickProgressPayload.ID)) {
      ServerPlayNetworking.send(player, new PickProgressPayload(pinsSet, outcome));
    }
  }
}
