package com.grahambartley.heistcraft.lock;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.config.BuiltInLockConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BuiltInLockSlotTest {

  @ParameterizedTest
  @CsvSource({"VAULT_DOOR,GOLD", "NETHERITE_DOOR,COPPER", "VAULT_HATCH,DIAMOND"})
  @DisplayName("each slot reads its own metal setting")
  void readsItsOwnMetal(final BuiltInLockSlot slot, final LockMetal metal) {
    assertEquals(
        metal,
        slot.metalIn(
            new BuiltInLockConfig(
                true, LockMetal.GOLD, LockMetal.COPPER, LockMetal.DIAMOND, false, 9)));
  }
}
