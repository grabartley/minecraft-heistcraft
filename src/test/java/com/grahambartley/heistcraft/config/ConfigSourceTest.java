package com.grahambartley.heistcraft.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.grahambartley.shared.config.api.ConfigValues;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ConfigSourceTest {

  private final AtomicReference<ConfigValues> values =
      new AtomicReference<>(ConfigValues.defaults(HeistCraftConfig.SPEC));
  private final ConfigSource source = new ConfigSource(values::get);

  @ParameterizedTest
  @ValueSource(ints = {1, 7, 64})
  @DisplayName("a changed value is read on the next look")
  void followsTheValues(final int capacity) {
    source.current();

    values.set(values.get().with(LockConfig.KEYRING_CAPACITY, capacity));

    assertEquals(capacity, source.current().locks().keyringCapacity());
  }

  @Test
  @DisplayName("the same config is handed out until a value changes")
  void readsOncePerChange() {
    assertSame(source.current(), source.current());
  }
}
