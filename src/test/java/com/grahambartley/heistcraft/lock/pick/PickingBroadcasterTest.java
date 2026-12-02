package com.grahambartley.heistcraft.lock.pick;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PickingBroadcasterTest {

  private static final UUID BURGLAR = UUID.fromString("11111111-2222-3333-4444-555555555555");

  @Test
  @DisplayName("a picker is named in the payload every player receives")
  void namesThePickers() {
    assertEquals(List.of(BURGLAR), PickingBroadcaster.payloadFor(Set.of(BURGLAR)).pickers());
  }

  @Test
  @DisplayName("an attempt ending sends the empty list that stops the pose")
  void sendsTheEmptyListThatEndsAPose() {
    assertTrue(PickingBroadcaster.payloadFor(Set.of()).pickers().isEmpty());
  }

  @Test
  @DisplayName("no pickers at all still sends a list rather than nothing")
  void treatsNothingAsNobody() {
    assertTrue(PickingBroadcaster.payloadFor(null).pickers().isEmpty());
  }
}
