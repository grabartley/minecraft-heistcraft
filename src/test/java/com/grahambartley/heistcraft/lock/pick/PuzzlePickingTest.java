package com.grahambartley.heistcraft.lock.pick;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.PickTier;
import com.grahambartley.heistcraft.skill.SkilledPlayers;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.server.network.ServerPlayerEntity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class PuzzlePickingTest {

  private static final Set<ServerPlayerEntity> LOCKSMITHS = new HashSet<>();
  private static final Set<ServerPlayerEntity> OVERLOADED = new HashSet<>();

  @BeforeAll
  static void easeTheLocks() {
    PuzzleEvents.DIFFICULTY.register(
        (player, lock) -> LOCKSMITHS.contains(player) ? lock.withLocksmithPerk() : lock);
    PuzzleEvents.DIFFICULTY.register(
        (player, lock) -> OVERLOADED.contains(player) ? lock.withStrainLeft(0.2) : lock);
  }

  private static int ticksToSnap(final ServerPlayerEntity player) {
    return PuzzlePicking.difficulty(player, PickTier.COPPER, PickTier.COPPER).ticksToSnap();
  }

  @ParameterizedTest(name = "rank {0}")
  @CsvSource({"0, 18", "1, 20", "2, 23", "3, 26"})
  @DisplayName("Soft Touch gives a stuck pick longer before it snaps")
  void softTouch(final int rank, final int ticks) {
    assertEquals(ticks, ticksToSnap(SkilledPlayers.knowing("ghost/soft_touch", rank)));
  }

  @Test
  @DisplayName("Soft Touch multiplies with a Locksmith's own cut")
  void withTheRole() {
    final ServerPlayerEntity player = SkilledPlayers.knowing("ghost/soft_touch", 3);
    LOCKSMITHS.add(player);
    assertEquals(34, ticksToSnap(player));
  }

  @Test
  @DisplayName("every cut together still leaves a fifth of the strain")
  void neverPastTheCap() {
    final ServerPlayerEntity player = SkilledPlayers.knowing("ghost/soft_touch", 3);
    LOCKSMITHS.add(player);
    OVERLOADED.add(player);
    assertEquals(90, ticksToSnap(player));
  }
}
