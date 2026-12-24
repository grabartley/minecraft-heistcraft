package com.grahambartley.heistcraft.client.heist;

import com.grahambartley.heistcraft.network.HeistResultPayload;
import com.grahambartley.heistcraft.vault.result.HeistResult;
import java.util.Optional;

public final class LatestHeist {

  private static Optional<HeistResult> latest = Optional.empty();

  private LatestHeist() {}

  public static void receive(final HeistResultPayload payload) {
    latest = Optional.of(payload.result());
  }

  public static Optional<HeistResult> result() {
    return latest;
  }

  public static void clear() {
    latest = Optional.empty();
  }
}
