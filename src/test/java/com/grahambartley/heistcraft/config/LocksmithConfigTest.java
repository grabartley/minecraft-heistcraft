package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LocksmithConfigTest {

  private static final LocksmithConfig DEFAULT = LocksmithConfig.DEFAULT;

  @Test
  @DisplayName("the defaults match the feature table")
  void defaultsMatchTheTable() {
    assertEquals(new LocksmithConfig(true, true, true, 1), DEFAULT);
  }

  @ParameterizedTest(name = "{0} emeralds clamps to {1}")
  @CsvSource({"0,1", "1,1", "16,16", "17,16"})
  @DisplayName("the key copying price stays inside its bounds")
  void clampsThePrice(final int given, final int expected) {
    assertEquals(expected, DEFAULT.withKeyCopyEmeralds(given).keyCopyEmeralds());
  }

  @Test
  @DisplayName("each with method changes only its own field")
  void withMethodsChangeOneField() {
    assertEquals(new LocksmithConfig(false, true, true, 1), DEFAULT.withLocksmithEnabled(false));
    assertEquals(
        new LocksmithConfig(true, false, true, 1), DEFAULT.withLocksmithShopsEnabled(false));
    assertEquals(new LocksmithConfig(true, true, false, 1), DEFAULT.withKeyCopyEnabled(false));
    assertEquals(new LocksmithConfig(true, true, true, 4), DEFAULT.withKeyCopyEmeralds(4));
  }
}
