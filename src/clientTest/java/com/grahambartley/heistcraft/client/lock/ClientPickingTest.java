package com.grahambartley.heistcraft.client.lock;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ClientPickingTest {

  private static final UUID BURGLAR = UUID.fromString("11111111-2222-3333-4444-555555555555");
  private static final UUID BYSTANDER = UUID.fromString("66666666-7777-8888-9999-aaaaaaaaaaaa");

  @Test
  @DisplayName("a player the server has not named is not picking")
  void nobodyPicksUntilTheServerSaysSo() {
    assertFalse(new ClientPicking().isPicking(BURGLAR));
  }

  @Test
  @DisplayName("the server's list is what decides who is picking")
  void takesThePickersTheServerSent() {
    final ClientPicking picking = new ClientPicking();
    picking.receive(List.of(BURGLAR));

    assertTrue(picking.isPicking(BURGLAR));
    assertFalse(picking.isPicking(BYSTANDER));
  }

  @Test
  @DisplayName("a later list replaces the one before it, so an ended attempt stops the pose")
  void replacesTheListItHeld() {
    final ClientPicking picking = new ClientPicking();
    picking.receive(List.of(BURGLAR));
    picking.receive(List.of(BYSTANDER));

    assertFalse(picking.isPicking(BURGLAR));
    assertTrue(picking.isPicking(BYSTANDER));
  }

  @Test
  @DisplayName("an empty list leaves nobody picking")
  void anEmptyListEndsEveryPose() {
    final ClientPicking picking = new ClientPicking();
    picking.receive(List.of(BURGLAR));
    picking.receive(List.of());

    assertFalse(picking.isPicking(BURGLAR));
  }

  @Test
  @DisplayName("leaving a server drops the pickers it drew")
  void clearsOnDisconnect() {
    final ClientPicking picking = new ClientPicking();
    picking.receive(List.of(BURGLAR));
    picking.clear();

    assertFalse(picking.isPicking(BURGLAR));
  }

  @Test
  @DisplayName("a missing list leaves nobody picking rather than throwing")
  void treatsNothingAsNobody() {
    final ClientPicking picking = new ClientPicking();
    picking.receive(List.of(BURGLAR));
    picking.receive(null);

    assertFalse(picking.isPicking(BURGLAR));
  }

  @Test
  @DisplayName("an unknown player is not picking")
  void anUnknownPlayerIsNotPicking() {
    assertFalse(new ClientPicking().isPicking(null));
  }
}
