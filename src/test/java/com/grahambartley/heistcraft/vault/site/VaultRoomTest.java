package com.grahambartley.heistcraft.vault.site;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.nbt.NbtOps;
import net.minecraft.util.math.BlockBox;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class VaultRoomTest {

  @Test
  @DisplayName("a room survives a save with its name and box")
  void codec() {
    final VaultRoom room = new VaultRoom("mint.foundry", new BlockBox(-4, 20, 3, 9, 26, 15));
    assertEquals(
        room,
        VaultRoom.CODEC
            .parse(NbtOps.INSTANCE, VaultRoom.CODEC.encodeStart(NbtOps.INSTANCE, room).getOrThrow())
            .getOrThrow());
  }
}
