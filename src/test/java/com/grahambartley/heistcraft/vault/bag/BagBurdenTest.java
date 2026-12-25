package com.grahambartley.heistcraft.vault.bag;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.skill.SkilledPlayers;
import net.minecraft.server.network.ServerPlayerEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class BagBurdenTest {

  @ParameterizedTest(name = "rank {0}, {1}")
  @CsvSource({
    "0, NONE, 0",
    "0, SLOWED, -0.10",
    "0, DRAGGED, -0.25",
    "1, SLOWED, -0.05",
    "1, DRAGGED, -0.15",
    "2, NONE, 0",
    "2, SLOWED, 0",
    "2, DRAGGED, -0.10"
  })
  @DisplayName("Heavy Lifter eases what each burden costs")
  void speedLost(final int rank, final Burden burden, final double lost) {
    assertEquals(
        lost, BagBurden.speedLost(SkilledPlayers.knowing("loud/heavy_lifter", rank), burden), 1e-9);
  }

  @ParameterizedTest(name = "rank {0}, dragged {1}")
  @CsvSource({"0, false, false", "0, true, true", "1, true, true", "2, true, false"})
  @DisplayName("a very heavy bag stops a sprint until the second rank of Heavy Lifter")
  void sprinting(final int rank, final boolean dragged, final boolean stops) {
    final ServerPlayerEntity player =
        SkilledPlayers.marked(SkilledPlayers.knowing("loud/heavy_lifter", rank), dragged);
    assertEquals(stops, BagBurden.stopsSprinting(player));
  }
}
