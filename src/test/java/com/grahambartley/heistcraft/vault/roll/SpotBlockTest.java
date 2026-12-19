package com.grahambartley.heistcraft.vault.roll;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SpotBlockTest {

  @Test
  @DisplayName("a missing property reads as empty")
  void property() {
    final SpotBlock block =
        new SpotBlock(new BlockPos.Mutable(1, 2, 3), RoomSpots.MARKER, Map.of("kind", "route"));

    assertEquals("route", block.property("kind"));
    assertEquals("", block.property("patrol"));
    assertEquals(BlockPos.class, block.pos().getClass());
  }
}
