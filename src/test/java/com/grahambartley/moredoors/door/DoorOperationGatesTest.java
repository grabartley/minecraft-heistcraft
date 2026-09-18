package com.grahambartley.moredoors.door;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DoorOperationGatesTest {

  @AfterEach
  void forgetTestGates() {
    DoorOperationGates.shared().clear();
  }

  @Test
  @DisplayName("a door with no gate registered against it opens")
  void opensWithNoGates() {
    assertTrue(DoorOperationGates.shared().allowsOpening(null, null));
  }

  @Test
  @DisplayName("a door every gate allows opens")
  void opensWhenEveryGateAgrees() {
    DoorOperationGates.shared().register((world, pos) -> true);
    DoorOperationGates.shared().register((world, pos) -> true);

    assertTrue(DoorOperationGates.shared().allowsOpening(null, null));
  }

  @Test
  @DisplayName("a single refusing gate keeps the door shut however many others allow it")
  void oneRefusalIsEnough() {
    DoorOperationGates.shared().register((world, pos) -> true);
    DoorOperationGates.shared().register((world, pos) -> false);
    DoorOperationGates.shared().register((world, pos) -> true);

    assertFalse(DoorOperationGates.shared().allowsOpening(null, null));
  }

  @Test
  @DisplayName("clearing the gates puts the door back to opening freely")
  void clearingRemovesEveryGate() {
    DoorOperationGates.shared().register((world, pos) -> false);
    DoorOperationGates.shared().clear();

    assertTrue(DoorOperationGates.shared().allowsOpening(null, null));
  }
}
