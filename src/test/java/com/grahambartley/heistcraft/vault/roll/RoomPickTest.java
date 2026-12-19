package com.grahambartley.heistcraft.vault.roll;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RoomPickTest {

  @Test
  @DisplayName("a pick survives a save")
  void codec() {
    final RoomPick pick = new RoomPick(3, List.of(new BlockPos(1, 2, 3), new BlockPos(4, 5, 6)));

    assertEquals(
        pick,
        RoomPick.CODEC
            .parse(NbtOps.INSTANCE, RoomPick.CODEC.encodeStart(NbtOps.INSTANCE, pick).getOrThrow())
            .getOrThrow());
  }
}
