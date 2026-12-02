package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class LockLabelTest {

  @Test
  @DisplayName("a label is a short prefixed run of the id's first digits")
  void shortensTheId() {
    assertEquals(
        "#111111", LockLabel.shortIdOf(UUID.fromString("11111111-2222-3333-4444-555555555555")));
  }

  @Test
  @DisplayName("labels are upper case whatever case the id arrived in")
  void upperCasesTheDigits() {
    assertEquals(
        "#ABCDEF", LockLabel.shortIdOf(UUID.fromString("abcdef01-2222-3333-4444-555555555555")));
  }

  @Test
  @DisplayName("two different locks read as two different labels")
  void tellsTwoLocksApart() {
    assertNotEquals(
        LockLabel.shortIdOf(UUID.fromString("11111111-2222-3333-4444-555555555555")),
        LockLabel.shortIdOf(UUID.fromString("66666666-7777-8888-9999-aaaaaaaaaaaa")));
  }

  @Test
  @DisplayName("there is no label without an id")
  void refusesAMissingId() {
    assertThrows(IllegalArgumentException.class, () -> LockLabel.shortIdOf(null));
  }
}
