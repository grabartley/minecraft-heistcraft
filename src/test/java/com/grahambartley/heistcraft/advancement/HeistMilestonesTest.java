package com.grahambartley.heistcraft.advancement;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.vault.ShippedVaultTypes;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class HeistMilestonesTest {

  private static VaultType shipped(final String name) {
    return ShippedVaultTypes.of(VaultTypes.key(name));
  }

  private static Stream<Arguments> escapes() {
    return Stream.of(
        Arguments.of("customs_house", true, false, Optional.of(DoorMilestone.FLOOD_ESCAPED)),
        Arguments.of("mint", true, false, Optional.of(DoorMilestone.POUR_ESCAPED)),
        Arguments.of("customs_house", false, false, Optional.empty()),
        Arguments.of("mint", true, true, Optional.empty()),
        Arguments.of("bank", true, false, Optional.empty()));
  }

  @ParameterizedTest
  @MethodSource("escapes")
  @DisplayName("an escape needs a begun failsafe and a player who did not fall")
  void escape(
      final String type,
      final boolean begun,
      final boolean fell,
      final Optional<DoorMilestone> expected) {
    assertEquals(expected, HeistMilestones.ofEscape(shipped(type), begun, fell));
  }

  @Test
  @DisplayName("a top prize taken at alarm earns nothing")
  void loud() {
    for (final VaultType type : ShippedVaultTypes.all().values()) {
      assertEquals(List.of(), HeistMilestones.ofTopPrize(type, false));
    }
  }

  @Test
  @DisplayName("a clean top prize is a clean run, and a clean Reserve is more")
  void clean() {
    assertEquals(
        List.of(DoorMilestone.VAULT_ROBBED_CLEAN),
        HeistMilestones.ofTopPrize(shipped("mint"), true));
    assertEquals(
        List.of(DoorMilestone.VAULT_ROBBED_CLEAN, DoorMilestone.RESERVE_ROBBED_QUIET),
        HeistMilestones.ofTopPrize(shipped("deep_reserve"), true));
  }
}
