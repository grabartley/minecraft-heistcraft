package com.grahambartley.heistcraft.awareness;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.skill.SkilledPlayers;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GuardSightTest {

  @ParameterizedTest(name = "Low Profile {0}, sneaking {1}, invisible {2}, glowing {3}")
  @CsvSource({
    "0, true, false, false, 8",
    "1, true, false, false, 7",
    "2, true, false, false, 6",
    "3, true, false, false, 5",
    "3, false, false, false, 12",
    "3, true, true, false, 3",
    "3, true, false, true, 16"
  })
  @DisplayName("a guard at night sees a player from the shortest range that applies")
  void rangeTo(
      final int rank,
      final boolean sneaking,
      final boolean invisible,
      final boolean glowing,
      final double range) {
    final ServerPlayerEntity player = SkilledPlayers.knowing("ghost/low_profile", rank);
    when(player.isSneaking()).thenReturn(sneaking);
    when(player.hasStatusEffect(StatusEffects.INVISIBILITY)).thenReturn(invisible);
    when(player.hasStatusEffect(StatusEffects.GLOWING)).thenReturn(glowing);
    assertEquals(range, GuardSight.rangeTo(12.0, player));
  }
}
