package com.grahambartley.heistcraft.advancement;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.vault.VaultType;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

class HeistMilestonesTest {

  private static Stream<Arguments> escapes() {
    return Stream.of(
        Arguments.of(
            VaultType.CUSTOMS_HOUSE, true, false, Optional.of(DoorMilestone.FLOOD_ESCAPED)),
        Arguments.of(VaultType.MINT, true, false, Optional.of(DoorMilestone.POUR_ESCAPED)),
        Arguments.of(VaultType.CUSTOMS_HOUSE, false, false, Optional.empty()),
        Arguments.of(VaultType.MINT, true, true, Optional.empty()),
        Arguments.of(VaultType.BANK, true, false, Optional.empty()));
  }

  @ParameterizedTest
  @MethodSource("escapes")
  @DisplayName("an escape needs a begun failsafe and a player who did not fall")
  void escape(
      final VaultType type,
      final boolean begun,
      final boolean fell,
      final Optional<DoorMilestone> expected) {
    assertEquals(expected, HeistMilestones.ofEscape(type, begun, fell));
  }

  @ParameterizedTest
  @EnumSource(VaultType.class)
  @DisplayName("a top prize taken at alarm earns nothing")
  void loud(final VaultType type) {
    assertEquals(List.of(), HeistMilestones.ofTopPrize(type, false));
  }

  @Test
  @DisplayName("a clean top prize is a clean run, and a clean Reserve is more")
  void clean() {
    assertEquals(
        List.of(DoorMilestone.VAULT_ROBBED_CLEAN),
        HeistMilestones.ofTopPrize(VaultType.MINT, true));
    assertEquals(
        List.of(DoorMilestone.VAULT_ROBBED_CLEAN, DoorMilestone.RESERVE_ROBBED_QUIET),
        HeistMilestones.ofTopPrize(VaultType.DEEP_RESERVE, true));
  }
}
