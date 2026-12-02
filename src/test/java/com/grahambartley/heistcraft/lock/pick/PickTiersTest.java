package com.grahambartley.heistcraft.lock.pick;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.config.PickTier;
import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PickTiersTest {

  @ParameterizedTest
  @CsvSource({"GOLD,GOLD", "COPPER,COPPER", "IRON,IRON", "DIAMOND,DIAMOND"})
  @DisplayName("every pickable metal maps to the tier of the same name")
  void everyPickableMetalHasItsTier(final LockMetal metal, final PickTier tier) {
    assertEquals(Optional.of(tier), PickTiers.of(metal));
    assertTrue(PickTiers.isPickable(metal));
  }

  @Test
  @DisplayName("netherite has no tier, because no pick turns it")
  void netheriteHasNoTier() {
    assertEquals(Optional.empty(), PickTiers.of(LockMetal.NETHERITE));
    assertFalse(PickTiers.isPickable(LockMetal.NETHERITE));
  }

  @Test
  @DisplayName("no metal at all is not pickable either")
  void noMetalIsNotPickable() {
    assertEquals(Optional.empty(), PickTiers.of(null));
    assertFalse(PickTiers.isPickable(null));
  }
}
