package com.grahambartley.heistcraft.advancement;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.vault.ShippedVaultTypes;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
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
  @DisplayName("a top prize taken above quiet heat earns nothing")
  void loud() {
    for (final VaultType type : ShippedVaultTypes.all().values()) {
      assertEquals(Optional.empty(), HeistMilestones.ofTopPrize(type, false));
    }
  }

  @Test
  @DisplayName("only the Reserve marks a top prize taken at quiet heat")
  void quietPrize() {
    assertEquals(Optional.empty(), HeistMilestones.ofTopPrize(shipped("mint"), true));
    assertEquals(
        Optional.of(DoorMilestone.RESERVE_ROBBED_QUIET),
        HeistMilestones.ofTopPrize(shipped("deep_reserve"), true));
  }

  @Test
  @DisplayName("only a getaway after a quiet run is marked")
  void getaway() {
    assertEquals(Optional.of(DoorMilestone.VAULT_ROBBED_QUIET), HeistMilestones.ofGetaway(true));
    assertEquals(Optional.empty(), HeistMilestones.ofGetaway(false));
  }
}
