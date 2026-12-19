package com.grahambartley.heistcraft.vault.roll;

import java.util.List;

public record InteriorPlan(List<InteriorSocket> sockets, int boxes) {

  public InteriorPlan {
    sockets = List.copyOf(sockets);
  }

  public boolean isEmpty() {
    return sockets.isEmpty();
  }
}
