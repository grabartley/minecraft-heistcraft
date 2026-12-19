package com.grahambartley.heistcraft.explosive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.grahambartley.heistcraft.explosive.GrenadeTargets.Thrower;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class GrenadeTargetsTest {

  @ParameterizedTest(name = "{0}")
  @EnumSource(Thrower.class)
  @DisplayName("a creative or spectator player is never affected")
  void exemptPlayersAreSpared(final Thrower thrower) {
    assertFalse(GrenadeTargets.affects(true, thrower, true, true));
  }

  @ParameterizedTest(name = "{0}, owner may hurt {1}, pvp {2}: {3}")
  @CsvSource({
    "NONE_OR_SELF, false, false, true",
    "NONE_OR_SELF, true, true, true",
    "OTHER_ENTITY, false, false, true",
    "OTHER_ENTITY, true, true, true",
    "ONLINE_PLAYER, true, false, true",
    "ONLINE_PLAYER, false, true, false",
    "ONLINE_PLAYER, false, false, false",
    "GONE, false, true, true",
    "GONE, true, false, false",
    "GONE, false, false, false"
  })
  @DisplayName("the thrower decides who else a grenade affects")
  void throwerDecides(
      final Thrower thrower,
      final boolean ownerMayHurt,
      final boolean pvp,
      final boolean affected) {
    assertEquals(affected, GrenadeTargets.affects(false, thrower, ownerMayHurt, pvp));
  }
}
