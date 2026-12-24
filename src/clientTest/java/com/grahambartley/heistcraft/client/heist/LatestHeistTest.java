package com.grahambartley.heistcraft.client.heist;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.crew.Approach;
import com.grahambartley.heistcraft.network.HeistResultPayload;
import com.grahambartley.heistcraft.vault.result.HeistResult;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class LatestHeistTest {

  private static HeistResult lasting(final long ticks) {
    return new HeistResult(Approach.GHOST, true, true, List.of(), ticks, 10, List.of());
  }

  @AfterEach
  void forget() {
    LatestHeist.clear();
  }

  @Test
  @DisplayName("the newest result is kept until the player leaves the server")
  void keepsTheNewest() {
    LatestHeist.receive(new HeistResultPayload(lasting(20L)));
    LatestHeist.receive(new HeistResultPayload(lasting(40L)));
    assertEquals(Optional.of(lasting(40L)), LatestHeist.result());

    LatestHeist.clear();
    assertEquals(Optional.empty(), LatestHeist.result());
  }
}
