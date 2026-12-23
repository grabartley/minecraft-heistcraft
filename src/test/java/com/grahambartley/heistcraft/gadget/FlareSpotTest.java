package com.grahambartley.heistcraft.gadget;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import java.util.Set;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FlareSpotTest {

  private static final BlockPos LANDED = new BlockPos(3, 64, 3);

  private static Optional<BlockPos> among(final BlockPos... free) {
    return FlareSpot.of(LANDED, Direction.EAST, Set.of(free)::contains);
  }

  @Test
  @DisplayName("the light goes where the flare landed when there is room")
  void whereItLanded() {
    assertEquals(Optional.of(LANDED), among(LANDED.up(), LANDED.offset(Direction.EAST), LANDED));
  }

  @Test
  @DisplayName("on carpet or grass the light goes one block out from the surface")
  void outFromTheSurface() {
    assertEquals(
        Optional.of(LANDED.offset(Direction.EAST)),
        among(LANDED.up(), LANDED.offset(Direction.EAST)));
  }

  @Test
  @DisplayName("otherwise the light goes in any free block beside it")
  void besideIt() {
    assertEquals(Optional.of(LANDED.west()), among(LANDED.west()));
  }

  @Test
  @DisplayName("a flare walled in on every side has nowhere to put its light")
  void walledIn() {
    assertEquals(Optional.empty(), among());
  }
}
