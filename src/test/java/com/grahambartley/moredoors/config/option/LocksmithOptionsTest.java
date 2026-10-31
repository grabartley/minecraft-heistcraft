package com.grahambartley.moredoors.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.moredoors.config.LocksmithConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LocksmithOptionsTest {

  private static final MoreDoorsConfig CHANGED =
      MoreDoorsConfig.DEFAULT.withLocksmith(new LocksmithConfig(false, false, false, 4));

  private static ConfigOption<MoreDoorsConfig> option(final String id) {
    return LocksmithOptions.section().option(id).orElseThrow();
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({
    "locksmith.locksmithEnabled,false",
    "locksmith.locksmithShopsEnabled,false",
    "locksmith.keyCopyEnabled,false",
    "locksmith.keyCopyEmeralds,4"
  })
  @DisplayName("each option reads its own field")
  void readsItsField(final String id, final String expected) {
    assertEquals(expected, option(id).displayValue(CHANGED));
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({
    "locksmith.locksmithEnabled,true",
    "locksmith.locksmithShopsEnabled,true",
    "locksmith.keyCopyEnabled,true",
    "locksmith.keyCopyEmeralds,1"
  })
  @DisplayName("each option defaults as the table says")
  void defaultsAsTheTableSays(final String id, final String expected) {
    assertEquals(expected, option(id).displayValue(MoreDoorsConfig.DEFAULT));
  }
}
