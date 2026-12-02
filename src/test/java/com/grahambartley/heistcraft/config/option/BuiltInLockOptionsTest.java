package com.grahambartley.heistcraft.config.option;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.EnglishText;
import com.grahambartley.heistcraft.config.BuiltInLockConfig;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.lock.LockMetal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class BuiltInLockOptionsTest {

  private static final HeistCraftConfig CUSTOM =
      HeistCraftConfig.DEFAULT.withBuiltInLocks(
          new BuiltInLockConfig(
              false, LockMetal.GOLD, LockMetal.COPPER, LockMetal.DIAMOND, true, 9));

  private static ConfigOption<HeistCraftConfig> option(final String id) {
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
  void writesItsOwnValue(final String id, final String value) {
    OptionWrites.assertWrites(option(id), CUSTOM, value);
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
    final ChoiceOption<HeistCraftConfig> option =
        assertInstanceOf(ChoiceOption.class, option(BuiltInLockOptions.VAULT_DOOR_METAL));

    assertTrue(option.choices().contains(metal.metal()));
    assertTrue(EnglishText.hasTextFor(OptionLabels.choiceKey(metal.metal())));
  }
}
