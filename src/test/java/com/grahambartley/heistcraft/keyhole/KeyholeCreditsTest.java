package com.grahambartley.heistcraft.keyhole;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.Set;
import java.util.UUID;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class KeyholeCreditsTest {

  private static final UUID PLAYER = UUID.randomUUID();
  private static final BlockPos PLATE = new BlockPos(0, 64, 0);

  @Test
  @DisplayName("a door opening soon after, close by, is credited to whoever used the switch")
  void creditsTheUser() {
    final KeyholeCredits credits = new KeyholeCredits();
    credits.record(PLAYER, World.OVERWORLD, PLATE, 100L);

    assertEquals(
        Set.of(PLAYER),
        credits.creditFor(
            World.OVERWORLD, PLATE.east(KeyholeCredits.REACH), 100L + KeyholeCredits.WINDOW_TICKS));
  }

  @Test
  @DisplayName("a door too late, too far, or in another dimension earns nothing")
  void leavesOutAnythingElse() {
    final KeyholeCredits credits = new KeyholeCredits();
    credits.record(PLAYER, World.OVERWORLD, PLATE, 100L);

    assertEquals(Set.of(), credits.creditFor(World.NETHER, PLATE, 100L));
    assertEquals(
        Set.of(), credits.creditFor(World.OVERWORLD, PLATE.east(KeyholeCredits.REACH + 1), 100L));
    assertEquals(
        Set.of(), credits.creditFor(World.OVERWORLD, PLATE, 101L + KeyholeCredits.WINDOW_TICKS));
  }
}
