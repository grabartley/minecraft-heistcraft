package com.grahambartley.moredoors.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.moredoors.config.LockConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class KeyringCapacityTest {

  @Test
  @DisplayName("with no server config installed a ring falls back to the shipped capacity")
  void fallsBackToTheShippedCapacity() {
    assertEquals(LockConfig.DEFAULT_KEYRING_CAPACITY, KeyringCapacity.current());
  }
}
