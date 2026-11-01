package com.grahambartley.moredoors.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.EnglishText;
import com.grahambartley.moredoors.config.BuiltInLockConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.lock.LockMetal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class BuiltInLockOptionsTest {

  private static final MoreDoorsConfig CUSTOM =
      MoreDoorsConfig.DEFAULT.withBuiltInLocks(
          new BuiltInLockConfig(
              false, LockMetal.GOLD, LockMetal.COPPER, LockMetal.DIAMOND, true, 9));

  private static ConfigOption<MoreDoorsConfig> option(final String id) {
    return BuiltInLockOptions.section().option(id).orElseThrow();
  }

  @ParameterizedTest
  @CsvSource({
    "builtInLocks.builtInLocksEnabled,false",
    "builtInLocks.vaultDoorMetal,gold",
    "builtInLocks.netheriteDoorMetal,copper",
    "builtInLocks.vaultHatchMetal,diamond",
    "builtInLocks.builtInStartsLocked,true"
  })
  @DisplayName("each option reads its own value out of the config")
  void readsItsOwnValue(final String id, final String value) {
    assertEquals(value, option(id).displayValue(CUSTOM));
  }

  @ParameterizedTest
  @CsvSource({
    "builtInLocks.builtInLocksEnabled,true",
    "builtInLocks.vaultDoorMetal,netherite",
    "builtInLocks.netheriteDoorMetal,iron",
    "builtInLocks.vaultHatchMetal,gold",
    "builtInLocks.builtInStartsLocked,false"
  })
  @DisplayName("each option writes its own value")
  @SuppressWarnings("unchecked")
  void writesItsOwnValue(final String id, final String value) {
    final ConfigChange<MoreDoorsConfig> change = option(id).propose(CUSTOM, value);

    assertEquals(
        value,
        option(id)
            .displayValue(
                ((ConfigChange.Accepted<MoreDoorsConfig>)
                        assertInstanceOf(ConfigChange.Accepted.class, change))
                    .value()));
  }

  @ParameterizedTest
  @CsvSource({
    "builtInLocks.vaultDoorMetal",
    "builtInLocks.netheriteDoorMetal",
    "builtInLocks.vaultHatchMetal"
  })
  @DisplayName("a metal option refuses anything but a metal")
  void refusesAnythingButAMetal(final String id) {
    assertInstanceOf(ConfigChange.Rejected.class, option(id).propose(CUSTOM, "mithril"));
  }

  @ParameterizedTest
  @EnumSource(LockMetal.class)
  @DisplayName("a metal option offers all five metals, each with a name to show")
  void offersEveryMetal(final LockMetal metal) {
    final ChoiceOption<MoreDoorsConfig> option =
        assertInstanceOf(ChoiceOption.class, option(BuiltInLockOptions.VAULT_DOOR_METAL));

    assertTrue(option.choices().contains(metal.metal()));
    assertTrue(EnglishText.hasTextFor(OptionLabels.choiceKey(metal.metal())));
  }
}
