package com.grahambartley.heistcraft.awareness;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AssaultsTest {

  @ParameterizedTest
  @CsvSource({"1000, true", "1100, true", "1101, false"})
  @DisplayName("an attacker is blamed for a death up to 5 seconds after the last blow")
  void blame(final long diedAt, final boolean blamed) {
    assertEquals(blamed, new Assaults.Assault(new UUID(1L, 2L), 1000L).isRecent(diedAt));
  }
}
