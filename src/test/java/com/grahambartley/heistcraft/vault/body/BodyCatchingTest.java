package com.grahambartley.heistcraft.vault.body;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.skill.SkilledPlayers;
import com.grahambartley.heistcraft.stealth.TakedownEvents;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.GuardBody;
import net.minecraft.server.network.ServerPlayerEntity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class BodyCatchingTest {

  @BeforeAll
  static void register() {
    BodyCatching.register();
  }

  @ParameterizedTest(name = "Dead Weight {0}, sneaking {1}, a guard {2}, lying {3}")
  @CsvSource({
    "0, true, true, true",
    "1, true, true, true",
    "2, false, true, true",
    "2, true, false, true",
    "2, true, true, false"
  })
  @DisplayName("a body falls unless a sneaking player with the second rank drops a plain guard")
  void falls(final int rank, final boolean sneaking, final boolean isGuard, final boolean lying) {
    final ServerPlayerEntity attacker = SkilledPlayers.knowing("ghost/dead_weight", rank);
    when(attacker.isSneaking()).thenReturn(sneaking);
    final CountingOrderEntity guard = mock(CountingOrderEntity.class);
    final GuardBody body = mock(GuardBody.class);
    when(guard.isGuard()).thenReturn(isGuard);
    when(guard.isLying()).thenReturn(lying);
    when(guard.body()).thenReturn(body);

    assertFalse(TakedownEvents.DROPPED.invoker().tryCatch(attacker, guard));
    verify(body, never()).pickUp(any());
  }
}
