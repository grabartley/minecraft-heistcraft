package com.grahambartley.heistcraft.vault.site;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.nbt.NbtOps;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DimensionKeyTest {

  @Test
  @DisplayName("a structure's key survives a save with its dimension")
  void codec() {
    final DimensionKey key = new DimensionKey(World.END, -42L);

    assertEquals(
        key,
        DimensionKey.CODEC
            .parse(
                NbtOps.INSTANCE, DimensionKey.CODEC.encodeStart(NbtOps.INSTANCE, key).getOrThrow())
            .getOrThrow());
  }
}
