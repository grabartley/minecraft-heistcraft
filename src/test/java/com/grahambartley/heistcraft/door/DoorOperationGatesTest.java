package com.grahambartley.heistcraft.door;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DoorOperationGatesTest {

  @Test
  @DisplayName("a door with no gate registered against it opens")
  void opensWithNoGates() {
    assertTrue(new DoorOperationGates().allowsOpening(null, null));
  }

  @Test
  @DisplayName("a door every gate allows opens")
  void opensWhenEveryGateAgrees() {
    final DoorOperationGates gates = new DoorOperationGates();
    gates.register((world, pos) -> true);
    gates.register((world, pos) -> true);

    assertTrue(gates.allowsOpening(null, null));
  }

  @Test
  @DisplayName("a single refusing gate keeps the door shut however many others allow it")
  void oneRefusalIsEnough() {
    final DoorOperationGates gates = new DoorOperationGates();
    gates.register((world, pos) -> true);
    gates.register((world, pos) -> false);
    gates.register((world, pos) -> true);

    assertFalse(gates.allowsOpening(null, null));
  }

  @Test
  @DisplayName("the gates every door asks are one shared list, not a fresh one per caller")
  void theSharedGatesAreShared() {
    assertTrue(DoorOperationGates.shared() == DoorOperationGates.shared());
  }

  @Test
  @DisplayName("a gate that is not there cannot refuse anything, so it is refused up front")
  void refusesToRegisterNothing() {
    assertThrows(NullPointerException.class, () -> new DoorOperationGates().register(null));
  }
}
